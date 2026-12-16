package cn.hamm.airpower.api.access;

import cn.hamm.airpower.api.base.ApiHelper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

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
    private Object before(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        apiHelper.beforeApiMethodCall(method, joinPoint.getArgs());
        Object body = joinPoint.proceed();
        Object controller = joinPoint.getTarget();
        return apiHelper.afterMethodCall(method, body, controller);
    }
}
