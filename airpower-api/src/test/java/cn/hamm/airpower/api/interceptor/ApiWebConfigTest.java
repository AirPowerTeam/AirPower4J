package cn.hamm.airpower.api.interceptor;

import cn.hamm.airpower.api.export.ExportConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <h2>API 静态资源注册单元测试</h2>
 *
 * @author Hamm.cn
 */
@DisplayName("API 静态资源注册单元测试")
class ApiWebConfigTest {

    /** 反射注入私有字段 */
    private static void inject(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    @DisplayName("默认 /tmp 目录映射为 /static/**")
    void defaultExportDirectoryMapped() throws Exception {
        ApiWebConfig config = new ApiWebConfig();
        inject(config, "exportConfig", new ExportConfig());
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        ResourceHandlerRegistration registration = mock(ResourceHandlerRegistration.class);
        when(registry.addResourceHandler("/static/**")).thenReturn(registration);
        when(registration.addResourceLocations(any(String[].class))).thenReturn(registration);

        config.addResourceHandlers(registry);

        verify(registry).addResourceHandler("/static/**");
        verify(registration).addResourceLocations("file:/tmp/");
    }

    @Test
    @DisplayName("导出目录为空时不注册静态映射")
    void blankExportDirectorySkipped() throws Exception {
        ExportConfig exportConfig = new ExportConfig();
        exportConfig.setExportPath("");
        ApiWebConfig config = new ApiWebConfig();
        inject(config, "exportConfig", exportConfig);
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);

        config.addResourceHandlers(registry);

        verify(registry, never()).addResourceHandler(any(String[].class));
    }
}
