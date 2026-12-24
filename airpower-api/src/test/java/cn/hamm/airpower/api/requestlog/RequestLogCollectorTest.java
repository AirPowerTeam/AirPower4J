package cn.hamm.airpower.api.requestlog;

import cn.hamm.airpower.api.access.AccessConfig;
import cn.hamm.airpower.api.base.ApiConfig;
import cn.hamm.airpower.api.base.ApiController;
import cn.hamm.airpower.core.TraceUtil;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * <h2>请求日志采集过滤器单元测试</h2>
 *
 * @author Hamm.cn
 */
@DisplayName("请求日志采集过滤器单元测试")
class RequestLogCollectorTest {

    /** 反射注入私有字段 */
    private static void inject(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /** 构造已注入依赖的采集过滤器 */
    private static RequestLogCollector createCollector(IRequestLogWriter writer, ApiConfig apiConfig) throws Exception {
        RequestLogCollector collector = new RequestLogCollector();
        //noinspection unchecked
        ObjectProvider<IRequestLogWriter> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(writer);
        inject(collector, "writerProvider", provider);
        inject(collector, "apiConfig", apiConfig);
        inject(collector, "accessConfig", new AccessConfig());
        return collector;
    }

    @Test
    @DisplayName("未注册写入接口时直接放行，不缓存请求响应")
    void noWriterPassesThrough() throws Exception {
        RequestLogCollector collector = createCollector(null, new ApiConfig());
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/user/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {
            assertFalse(req instanceof org.springframework.web.util.ContentCachingRequestWrapper,
                    "无写入实现时不应包装请求");
            res.getWriter().write("ok");
        };

        collector.doFilter(request, response, chain);

        assertEquals("ok", response.getContentAsString());
    }

    @Test
    @DisplayName("完整拼装请求日志数据并异步交给写入接口")
    void collectsAllFields() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<RequestLogData> captured = new AtomicReference<>();
        RequestLogCollector collector = createCollector(data -> {
            captured.set(data);
            latch.countDown();
        }, new ApiConfig());

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/user/login");
        request.setRemoteAddr("127.0.0.1");
        request.addHeader("User-Agent", "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Mobile/15E148");
        request.setContent("{\"email\":\"admin@hamm.cn\"}".getBytes(StandardCharsets.UTF_8));
        request.setAttribute(ApiController.CURRENT_USER_ID, "1");
        request.setAttribute(RequestLogInterceptor.DESCRIPTION_ATTRIBUTE, "用户-账号密码登录");
        TraceUtil.setTraceId("test-trace-id");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {
            assertInstanceOf(org.springframework.web.util.ContentCachingRequestWrapper.class, req);
            // ContentCachingRequestWrapper 只在下游读取输入流后才缓存请求体
            req.getInputStream().readAllBytes();
            res.setContentType("application/json");
            res.getWriter().write("{\"code\":200}");
        };

        collector.doFilter(request, response, chain);

        assertTrue(latch.await(5, TimeUnit.SECONDS), "写入接口应在 5 秒内被调用");
        assertEquals("{\"code\":200}", response.getContentAsString());
        RequestLogData data = captured.get();
        assertNotNull(data);
        assertEquals("用户-账号密码登录", data.getName());
        assertEquals("/user/login", data.getUrl());
        assertEquals("POST", data.getMethod());
        assertEquals("127.0.0.1", data.getIp());
        assertEquals("test-trace-id", data.getTraceId());
        assertEquals(1L, data.getUserId());
        assertEquals("Phone", data.getDevice());
        assertEquals("iOS", data.getOs());
        assertTrue(data.getDuration() >= 0);
        assertTrue(data.getRequestHeaders().contains("User-Agent"));
        assertEquals("{\"email\":\"admin@hamm.cn\"}", data.getRequestBody());
        assertEquals("{\"code\":200}", data.getResponseBody());
        TraceUtil.clearTraceId();
    }

    @Test
    @DisplayName("命中黑名单或 /static 路径时不采集")
    void blacklistAndStaticSkipped() throws Exception {
        AtomicReference<RequestLogData> captured = new AtomicReference<>();
        ApiConfig apiConfig = new ApiConfig();
        apiConfig.setRequestLogBlacklist(new String[]{"getPage$", "^/user/getMyInfo$"});
        RequestLogCollector collector = createCollector(data -> captured.set(data), apiConfig);

        for (String uri : new String[]{"/user/getPage", "/user/getMyInfo", "/static/2026/test.csv"}) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", uri);
            collector.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
        }
        // 等待异步任务窗口，确保没有投递
        Thread.sleep(100);
        assertNull(captured.get(), "黑名单与静态路径请求不应写入日志");
    }

    @Test
    @DisplayName("写入接口抛异常时不影响主请求响应")
    void writerFailureDoesNotBreakRequest() throws Exception {
        RequestLogCollector collector = createCollector(data -> {
            throw new IllegalStateException("模拟写入失败");
        }, new ApiConfig());
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/user/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> res.getWriter().write("success");

        collector.doFilter(request, response, chain);

        assertEquals("success", response.getContentAsString());
    }
}
