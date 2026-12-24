package cn.hamm.airpower.api.requestlog;

import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.reflect.Description;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * <h2>请求日志接口描述拦截器</h2>
 *
 * @author Hamm.cn
 * @apiNote 在 MVC 拦截阶段读取「控制器类 {@link Description} - 处理方法 {@link Description}」，
 * 缓存到 request 属性供 {@link RequestLogCollector} 使用（如「用户-新增」）；
 * 优先于鉴权拦截器执行，确保 401/403 请求也能记录接口名称
 */
@Component
public class RequestLogInterceptor implements HandlerInterceptor {
    /** 请求目标描述缓存属性名 */
    public static final String DESCRIPTION_ATTRIBUTE = RequestLogInterceptor.class.getName() + ".description";

    @Override
    public boolean preHandle(
            @NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler
    ) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Description methodDescription = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), Description.class);
        if (methodDescription == null || !StringUtil.hasText(methodDescription.value())) {
            return true;
        }
        // 方法描述为空时留空；有方法描述时拼接所在控制器类的描述，如「用户-新增」
        Description classDescription = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), Description.class);
        String className = classDescription != null && StringUtil.hasText(classDescription.value())
                ? classDescription.value().trim()
                : "";
        String methodName = methodDescription.value().trim();
        request.setAttribute(DESCRIPTION_ATTRIBUTE, StringUtil.hasText(className) ? className + "-" + methodName : methodName);
        return true;
    }
}
