package cn.hamm.airpower.api.interceptor;

import cn.hamm.airpower.api.base.ApiConfig;
import cn.hamm.airpower.api.base.ApiHelper;
import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.TraceUtil;
import cn.hamm.airpower.core.http.HttpConstant;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * <h2>API 请求拦截器</h2>
 *
 * @author Hamm.cn
 * @apiNote 承担原 {@code RequestMappingAspect} 的「调用前」职责：设置 TraceId 与权限校验。
 * 基于 Spring MVC 拦截器而非 AOP 代理，因此 {@code final} 的接口方法同样受保护。
 */
@Component
public class ApiInterceptor implements HandlerInterceptor {
    /**
     * 响应阶段读取控制器实例的请求属性名
     */
    public static final String API_CONTROLLER_ATTRIBUTE = ApiInterceptor.class.getName() + ".controller";

    @Autowired
    private ApiHelper apiHelper;

    @Autowired
    private ApiConfig apiConfig;

    @Autowired
    private HttpServletRequest request;

    @Override
    public boolean preHandle(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull Object handler
    ) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Method method = handlerMethod.getMethod();
        TraceUtil.setTraceId(getTraceId());
        // 缓存控制器实例，供响应增强阶段做脱敏/白名单处理
        // （beforeBodyWrite 阶段 BEST_MATCHING_HANDLER_ATTRIBUTE 已被清除）
        request.setAttribute(API_CONTROLLER_ATTRIBUTE, handlerMethod.getBean());
        apiHelper.beforeApiMethodCall(method, handlerMethod.getBeanType());
        return true;
    }

    /**
     * 生成或透传 TraceId
     *
     * @return TraceId
     */
    private String getTraceId() {
        Boolean traceInHeader = apiConfig.getTraceInHeader();
        if (Boolean.TRUE.equals(traceInHeader)) {
            String traceId = request.getHeader(HttpConstant.Header.TRACE_ID);
            if (StringUtil.hasText(traceId)) {
                return traceId;
            }
        }
        return UUID.randomUUID().toString();
    }
}
