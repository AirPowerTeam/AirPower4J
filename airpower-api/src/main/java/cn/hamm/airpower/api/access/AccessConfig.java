package cn.hamm.airpower.api.access;

import cn.hamm.airpower.core.datetime.DateTimeUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

/**
 * <h2>授权相关配置文件</h2>
 *
 * @author Hamm.cn
 */
@Data
@Configuration
@ConfigurationProperties("airpower.api.access")
public class AccessConfig {
    /**
     * 身份令牌有效期，单位：秒。默认一天
     */
    private long authorizeExpireSecond = DateTimeUtil.SECOND_PER_DAY;

    /**
     * 授权拦截器
     */
    private Class<? extends AbstractAccessInterceptor> accessInterceptorClass = null;

    /**
     * {@code AccessToken} 的密钥
     */
    private String accessTokenSecret;

    /**
     * 身份令牌所在的请求参数名或请求头名
     */
    private String authorizeHeader = HttpHeaders.AUTHORIZATION;
}
