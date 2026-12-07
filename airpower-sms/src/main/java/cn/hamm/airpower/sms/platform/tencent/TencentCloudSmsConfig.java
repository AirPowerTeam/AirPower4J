package cn.hamm.airpower.sms.platform.tencent;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * <h2>腾讯云短信配置</h2>
 *
 * @author Hamm.cn
 */
@Data
@Configuration
@ConfigurationProperties("airpower.sms.tencent")
public class TencentCloudSmsConfig {
    /**
     * 腾讯云 SecretId
     */
    private String secretId = "";

    /**
     * 腾讯云 SecretKey
     */
    private String secretKey = "";

    /**
     * 腾讯云appId
     */
    private String tencentSmsAppId = "";

    /**
     * 区域
     */
    private String region = "ap-guangzhou";

    /**
     * 端点
     */
    private String endpoint = "sms.tencentcloudapi.com";
}
