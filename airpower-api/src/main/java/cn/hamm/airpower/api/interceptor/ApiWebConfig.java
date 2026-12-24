package cn.hamm.airpower.api.interceptor;

import cn.hamm.airpower.api.export.ExportConfig;
import cn.hamm.airpower.api.requestlog.RequestLogInterceptor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * <h2>API 拦截器与静态资源注册配置</h2>
 *
 * @author Hamm.cn
 * @apiNote 由框架自动配置扫描注册，业务侧无需重复声明；
 * 将导出目录映射为 {@code /static/**}，供前端下载导出的 CSV 文件
 */
@Configuration
public class ApiWebConfig implements WebMvcConfigurer {
    @Autowired
    private ApiInterceptor apiInterceptor;

    @Autowired
    private ExportConfig exportConfig;

    @Autowired
    private RequestLogInterceptor requestLogInterceptor;

    @Override
    public void addInterceptors(@NotNull InterceptorRegistry registry) {
        // 以最高优先级读取接口 @Description，确保鉴权失败的请求也能记录接口名称
        registry.addInterceptor(requestLogInterceptor).order(Ordered.HIGHEST_PRECEDENCE);
        registry.addInterceptor(apiInterceptor);
    }

    @Override
    public void addResourceHandlers(@NotNull ResourceHandlerRegistry registry) {
        String path = exportConfig.getExportPath();
        // 导出目录为空或相对路径时不注册静态映射，避免把工作目录暴露到 /static/**
        Path p = Paths.get(path);
        if (!StringUtils.hasText(path) || !p.isAbsolute()) {
            return;
        }
        String absoluteDirectory = p.toAbsolutePath().normalize().toString();
        registry.addResourceHandler("/static/**")
                .addResourceLocations("file:" + absoluteDirectory + "/");
    }
}
