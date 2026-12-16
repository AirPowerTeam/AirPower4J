package cn.hamm.airpower.api.mcp;

import cn.hamm.airpower.api.base.ApiHelper;
import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.TraceUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * <h2>MCP工具切面</h2>
 *
 * @author Hamm.cn
 */
@Slf4j
@Aspect
@Component
public class McpToolAspect {
    @Autowired
    private ApiHelper apiHelper;

    /**
     * <h2>环绕通知</h2>
     */
    @Around("@annotation(org.springframework.ai.tool.annotation.Tool)")
    public Object around(@NotNull ProceedingJoinPoint joinPoint) throws Throwable {
        TraceUtil.resetTraceId();
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Tool tool = method.getAnnotation(Tool.class);
        String name = tool.name();
        if (!StringUtil.hasText(name)) {
            name = method.getName();
        }
        Object[] args = joinPoint.getArgs();
        String params = String.join(",", Arrays.stream(args).map(String::valueOf).toArray(String[]::new));
        log.info("[MCP][TOOL][call] {}({})", name, params);
        apiHelper.beforeApiMethodCall(method);
        Object body = joinPoint.proceed();
        return apiHelper.afterMethodCall(method, body, null);
    }
}
