package cn.hamm.airpower.api.mcp;

import org.jetbrains.annotations.NotNull;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <h2>McpTool辅助类</h2>
 *
 * @author Hamm.cn
 */
@Component
public class McpToolHelper implements ApplicationContextAware {
    /**
     * 存储McpTool
     */
    private final Map<String, Method> toolMethods = new ConcurrentHashMap<>();

    /**
     * 设置Spring应用上下文
     */
    @Override
    public void setApplicationContext(@NotNull ApplicationContext applicationContext) {
        for (String beanName : applicationContext.getBeanNamesForType(Object.class)) {
            Class<?> clazz = applicationContext.getType(beanName);
            if (clazz == null) {
                continue;
            }
            for (Method method : clazz.getDeclaredMethods()) {
                Tool tool = method.getAnnotation(Tool.class);
                if (Objects.isNull(tool)) {
                    continue;
                }
                String key = tool.name().isBlank() ? method.getName() : tool.name();
                toolMethods.put(key, method);
            }
        }
    }

    /**
     * 根据名称获取McpTool
     */
    public Method getMethod(String toolName) {
        return toolMethods.get(toolName);
    }

    /**
     * 获取所有McpTool
     */
    public Map<String, Method> getMcpToolList() {
        return Collections.unmodifiableMap(toolMethods);
    }
}