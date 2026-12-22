package cn.hamm.airpower.api.interceptor;

import cn.hamm.airpower.api.base.ApiController;
import cn.hamm.airpower.api.base.ApiHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * <h2>API 响应处理增强</h2>
 *
 * @author Hamm.cn
 * @apiNote 承担原 {@code RequestMappingAspect} 的「调用后」职责：打印请求日志、响应脱敏与响应日志。
 * 基于 MVC 的 {@link ResponseBodyAdvice} 而非 AOP 代理，{@code final} 的接口方法同样生效。
 */
@RestControllerAdvice
public class ApiResponseBodyAdvice implements ResponseBodyAdvice<Object> {
    @Autowired
    private ApiHelper apiHelper;

    @Override
    public boolean supports(@NotNull MethodParameter returnType, @NotNull Class converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            @NotNull MethodParameter returnType,
            @NotNull MediaType selectedContentType,
            @NotNull Class selectedConverterType,
            @NotNull ServerHttpRequest serverRequest,
            @NotNull ServerHttpResponse serverResponse
    ) {
        Method method = returnType.getMethod();
        // 请求日志依赖 RequestCacheFilter 缓存的请求体；此刻 Controller 已消费过 body，缓存可读
        apiHelper.printRequestLog(method, getCachedBody(serverRequest));
        return apiHelper.afterMethodCall(method, body, getController(serverRequest));
    }

    /**
     * 获取缓存的请求体字符串
     *
     * @param serverRequest 请求
     * @return 请求体字符串，未缓存时返回 {@code null}
     */
    private Object getCachedBody(ServerHttpRequest serverRequest) {
        if (!(serverRequest instanceof ServletServerHttpRequest servletRequest)) {
            return null;
        }
        HttpServletRequest request = servletRequest.getServletRequest();
        if (!(request instanceof ContentCachingRequestWrapper wrapper)) {
            return null;
        }
        byte[] content = wrapper.getContentAsByteArray();
        return content.length == 0 ? null : new String(content, StandardCharsets.UTF_8);
    }

    /**
     * 获取处理当前请求的控制器实例
     *
     * @param serverRequest 请求
     * @return 控制器实例，非 HandlerMethod 请求返回 {@code null}
     */
    private Object getController(ServerHttpRequest serverRequest) {
        if (!(serverRequest instanceof ServletServerHttpRequest servletRequest)) {
            return null;
        }
        Object handler = servletRequest.getServletRequest().getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE);
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return null;
        }
        Object bean = handlerMethod.getBean();
        // 异常路径下 handler 可能是非控制器 bean（如异常处理器），只处理 ApiController
        return bean instanceof ApiController ? bean : null;
    }
}
