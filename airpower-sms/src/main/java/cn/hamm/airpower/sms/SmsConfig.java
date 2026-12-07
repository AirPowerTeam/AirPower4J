package cn.hamm.airpower.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * <h2>短信配置</h2>
 *
 * @author Hamm.cn
 */
@Data
@Configuration
@ConfigurationProperties("airpower.sms")
public class SmsConfig {

    /**
     * 默认短信平台
     *
     * @apiNote 需与平台类上 {@link SmsPlatform#value()} 一致
     */
    private String defaultPlatform = "";
}
