package cn.hamm.airpower.api.interceptor.filter;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * <h2>请求缓存过滤器自动配置</h2>
 *
 * @author Hamm.cn
 * @apiNote 由框架自动注册，业务侧无需再手动声明 {@code FilterRegistrationBean}；
 * 业务侧若已注册同名 Bean，本配置自动让位
 */
@Configuration
public class RequestCacheFilterConfig {
    /**
     * 注册请求缓存过滤器
     *
     * @param requestCacheFilter 过滤器实例
     * @return 过滤器注册对象
     */
    @Bean
    @ConditionalOnMissingBean(name = "requestCacheFilterRegistration")
    public FilterRegistrationBean<RequestCacheFilter> requestCacheFilterRegistration(RequestCacheFilter requestCacheFilter) {
        FilterRegistrationBean<RequestCacheFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(requestCacheFilter);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
