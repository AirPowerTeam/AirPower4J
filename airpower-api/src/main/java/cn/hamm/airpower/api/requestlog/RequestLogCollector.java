package cn.hamm.airpower.api.requestlog;

import cn.hamm.airpower.api.RequestUtil;
import cn.hamm.airpower.api.access.AccessConfig;
import cn.hamm.airpower.api.base.ApiConfig;
import cn.hamm.airpower.api.base.ApiController;
import cn.hamm.airpower.core.Json;
import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.TaskUtil;
import cn.hamm.airpower.core.TraceUtil;
import cn.hamm.airpower.core.access.AccessTokenUtil;
import cn.hamm.airpower.core.http.BrowserUtil;
import cn.hamm.airpower.core.http.UserAgentUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static cn.hamm.airpower.core.http.HttpConstant.Header.USER_AGENT;

/**
 * <h2>请求日志采集过滤器</h2>
 *
 * @author Hamm.cn
 * @apiNote 只负责拼装 {@link RequestLogData}，不执行任何持久化；由业务侧 {@link IRequestLogWriter} 实现写入逻辑。
 * 未注册 {@link IRequestLogWriter} 时直接放行，不产生缓存开销。
 * 以 {@code HIGHEST_PRECEDENCE + 10} 执行，先于公共库 {@code RequestCacheFilter} 缓存请求/响应包体；
 * 响应写回客户端后异步投递给写入接口，采集与写入失败均不影响主请求
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
@Slf4j
public class RequestLogCollector extends OncePerRequestFilter {
    /**
     * 单字段最大入库字符数（text 列按 UTF-8 最多 65535 字节，中文按 3 字节估算留足余量）
     */
    private static final int MAX_CONTENT_LENGTH = 10000;

    /**
     * 静态资源目录
     */
    private static final String STATIC_DIR = "/static";

    @Autowired
    private ObjectProvider<IRequestLogWriter> writerProvider;

    @Autowired
    private ApiConfig apiConfig;

    @Autowired
    private AccessConfig accessConfig;

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain
    ) throws ServletException, IOException {
        IRequestLogWriter writer = writerProvider.getIfAvailable();
        if (writer == null) {
            filterChain.doFilter(request, response);
            return;
        }
        String uri = request.getRequestURI();
        // 所有 /static 路径（导出文件下载等二进制流）及命中 URL 黑名单的请求均不记录
        if (uri.startsWith(STATIC_DIR) || isBlacklisted(uri)) {
            filterChain.doFilter(request, response);
            return;
        }
        long startTime = System.currentTimeMillis();
        boolean upload = RequestUtil.isUploadRequest(request);
        // 文件上传流可能很大，不缓存包体；其余请求统一包装以读取请求包体
        HttpServletRequest cachedRequest = upload || request instanceof ContentCachingRequestWrapper
                ? request
                : new ContentCachingRequestWrapper(request, apiConfig.getMaxRequestCacheLimit());
        ContentCachingResponseWrapper cachedResponse = new ContentCachingResponseWrapper(response);
        try {
            filterChain.doFilter(cachedRequest, cachedResponse);
        } finally {
            // copyBodyToResponse 会清空内部缓存，必须先读取响应内容再写回真实响应
            String responseBody = getCachedResponseBody(cachedResponse);
            cachedResponse.copyBodyToResponse();
            collectAndWrite(cachedRequest, responseBody, startTime, writer);
        }
    }

    /**
     * 拼装请求日志数据并异步交给写入接口
     *
     * @param request      请求（可能被缓存包装）
     * @param responseBody 响应包体
     * @param startTime    请求开始时间（毫秒）
     * @param writer       业务侧提供的写入接口实现
     */
    private void collectAndWrite(
            HttpServletRequest request, String responseBody, long startTime, IRequestLogWriter writer
    ) {
        try {
            String traceId = TraceUtil.getTraceId();
            String uri = StringUtil.isEmpty(request.getRequestURI()) ? "" : request.getRequestURI();
            Object description = request.getAttribute(RequestLogInterceptor.DESCRIPTION_ATTRIBUTE);
            String userAgent = request.getHeader(USER_AGENT);
            RequestLogData data = new RequestLogData()
                    // 接口名称取 @Description，读不到时留空，不回填 URL
                    .setName(description instanceof String text && StringUtil.hasText(text) ? text : null)
                    .setUrl(uri)
                    .setMethod(request.getMethod())
                    .setIp(RequestUtil.getIpAddress(request))
                    .setTraceId(traceId == null ? "" : traceId)
                    .setUserId(resolveUserId(request))
                    .setDevice(UserAgentUtil.getDevice(userAgent))
                    .setBrowser(BrowserUtil.getBrowser(userAgent))
                    .setOs(UserAgentUtil.getOs(userAgent))
                    .setDuration((int) (System.currentTimeMillis() - startTime))
                    .setRequestHeaders(truncate(Json.toString(getHeaderMap(request))))
                    .setRequestBody(truncate(getCachedRequestBody(request)))
                    .setResponseBody(truncate(responseBody));
            // TaskUtil 队列满会抛 ServiceException，捕获后只记日志，绝不影响主请求
            TaskUtil.run(() -> writer.write(data));
        } catch (Exception exception) {
            log.warn("采集请求日志失败: {}", exception.getMessage());
        }
    }

    /**
     * 判断请求 URL 是否命中黑名单
     *
     * @param uri 请求路径
     * @return 命中返回 {@code true}
     * @apiNote 每条规则按正则匹配，因此既能写关键词（子串），也能写正则（如 {@code getPage$}）
     */
    private boolean isBlacklisted(String uri) {
        String[] blacklist = apiConfig.getRequestLogBlacklist();
        if (blacklist == null) {
            return false;
        }
        for (String pattern : blacklist) {
            if (!StringUtil.hasText(pattern)) {
                continue;
            }
            try {
                if (Pattern.compile(pattern).matcher(uri).find()) {
                    return true;
                }
            } catch (PatternSyntaxException exception) {
                log.warn("请求日志黑名单正则无效，已忽略: {}", pattern);
            }
        }
        return false;
    }

    /**
     * 提取当前登录用户 ID
     *
     * @param request 请求
     * @return 用户 ID，未登录或令牌无效时返回 {@code null}
     */
    private @Nullable Long resolveUserId(@NotNull HttpServletRequest request) {
        Object attribute = request.getAttribute(ApiController.CURRENT_USER_ID);
        if (attribute != null) {
            try {
                return Long.valueOf(attribute.toString());
            } catch (NumberFormatException ignored) {
                // 属性格式异常时继续尝试从令牌解析
            }
        }
        String header = accessConfig.getAuthorizeHeader();
        String token = request.getParameter(header);
        if (!StringUtils.hasText(token)) {
            token = request.getHeader(header);
        }
        if (!StringUtils.hasText(token)) {
            return null;
        }
        try {
            return AccessTokenUtil.create().verify(token, accessConfig.getAccessTokenSecret()).getPayloadId();
        } catch (Exception exception) {
            return null;
        }
    }

    /**
     * 收集全部请求头
     *
     * @param request 请求
     * @return 请求头键值映射
     */
    private @NotNull Map<String, String> getHeaderMap(@NotNull HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        if (names == null) {
            return headers;
        }
        for (String name : Collections.list(names)) {
            headers.put(name, request.getHeader(name));
        }
        return headers;
    }

    /**
     * 读取缓存的请求包体
     *
     * @param request 请求
     * @return 请求包体字符串
     */
    private @NotNull String getCachedRequestBody(HttpServletRequest request) {
        if (!(request instanceof ContentCachingRequestWrapper wrapper)) {
            return "";
        }
        byte[] content = wrapper.getContentAsByteArray();
        return content.length == 0 ? "" : new String(content, StandardCharsets.UTF_8);
    }

    /**
     * 读取缓存的响应包体
     *
     * @param response 响应缓存包装
     * @return 响应包体字符串
     * @apiNote 需在 {@link ContentCachingResponseWrapper#copyBodyToResponse()} 之前调用，
     * 该方法会清空内部缓存
     */
    private @NotNull String getCachedResponseBody(@NotNull ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        return content.length == 0 ? "" : new String(content, StandardCharsets.UTF_8);
    }

    /**
     * 截断超长内容，避免撑爆数据库 text 列
     *
     * @param content 原始内容
     * @return 截断后的内容
     */
    private @NotNull String truncate(String content) {
        if (content == null) {
            return "";
        }
        return content.length() <= MAX_CONTENT_LENGTH
                ? content
                : content.substring(0, MAX_CONTENT_LENGTH) + "...(已截断)";
    }
}
