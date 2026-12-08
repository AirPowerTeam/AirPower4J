package cn.hamm.airpower.sms.platform.aliyun;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * <h2>阿里云短信配置</h2>
 *
 * @author Hamm.cn
 */
@Data
@Configuration
@ConfigurationProperties("airpower.sms.aliyun")
public class AliyunSmsConfig {
    /**
     * 阿里云 AccessKeyId
     */
    private String accessKeyId = "";

    /**
     * 阿里云 AccessKeySecret
     */
    private String accessKeySecret = "";

    /**
     * 阿里云短信接口地址
     */
    private String endpoint = "dysmsapi.aliyuncs.com";
}
