package cn.hamm.airpower.api.interceptor;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * <h2>API 拦截器注册配置</h2>
 *
 * @author Hamm.cn
 * @apiNote 由框架自动配置扫描注册，业务侧无需重复声明
 */
@Configuration
public class ApiWebConfig implements WebMvcConfigurer {
    @Autowired
    private ApiInterceptor apiInterceptor;

    @Override
    public void addInterceptors(@NotNull InterceptorRegistry registry) {
        registry.addInterceptor(apiInterceptor);
    }
}
