package cn.hamm.airpower.api.access;

import cn.hamm.airpower.api.base.ApiConfig;
import cn.hamm.airpower.api.base.ApiHelper;
import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.TraceUtil;
import cn.hamm.airpower.core.http.HttpConstant;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.UUID;

/**
 * <h2>请求映射切面</h2>
 *
 * @author Hamm.cn
 */
@Aspect
@Component
public class RequestMappingAspect {
    @Autowired
    private ApiHelper apiHelper;

    @Autowired
    private ApiConfig apiConfig;

    @Autowired
    private HttpServletRequest request;

    /**
     * <h2>前置通知</h2>
     */
    private Object before(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        TraceUtil.setTraceId(getTraceId());
        apiHelper.printRequestLog(method, joinPoint.getArgs());
        apiHelper.beforeApiMethodCall(method);
        Object body = joinPoint.proceed();
        Object controller = joinPoint.getTarget();
        return apiHelper.afterMethodCall(method, body, controller);
    }

    /**
     * <h2>获取 TraceId</h2>
     *
     * @return TraceId
     */
    private String getTraceId() {
        Boolean traceInHeader = apiConfig.getTraceInHeader();
        if (Objects.nonNull(traceInHeader) && traceInHeader) {
            String traceId = request.getHeader(HttpConstant.Header.TRACE_ID);
            if (StringUtil.hasText(traceId)) {
                return traceId;
            }
        }
        return UUID.randomUUID().toString();
    }

    /**
     * <h2>前置通知</h2>
     */
    @Around("@annotation(org.springframework.web.bind.annotation.RequestMapping)")
    public Object beforeRequest(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        return before(joinPoint);
    }

    /**
     * <h2>前置通知</h2>
     */
    @Around("@annotation(org.springframework.web.bind.annotation.GetMapping)")
    public Object beforeGet(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        return before(joinPoint);
    }

    /**
     * <h2>前置通知</h2>
     */
    @Around("@annotation(org.springframework.web.bind.annotation.PostMapping)")
    public Object beforePost(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        return before(joinPoint);
    }

    /**
     * <h2>前置通知</h2>
     */
    @Around("@annotation(org.springframework.web.bind.annotation.PutMapping)")
    public Object beforePut(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        return before(joinPoint);
    }

    /**
     * <h2>前置通知</h2>
     */
    @Around("@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public Object beforeDelete(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        return before(joinPoint);
    }

    /**
     * <h2>前置通知</h2>
     */
    @Around("@annotation(org.springframework.web.bind.annotation.PatchMapping)")
    public Object beforePatch(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        return before(joinPoint);
    }
}
