package cn.hamm.airpower.open;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * <h2>全局默认配置文件</h2>
 *
 * @author Hamm.cn
 */
@Data
@Configuration
@ConfigurationProperties("airpower.open")
public class OpenConfig {
    /**
     * 私钥
     */
    static String PRIVATE_KEY;

    /**
     * 开放接口基础错误码
     */
    static int OPEN_BASE_CODE;

    /**
     * 私钥
     */
    private String privateKey = "";

    /**
     * 开放接口基础错误码
     */
    private Integer openBaseCode = 100000;

    /**
     * 同步配置
     */
    @PostConstruct
    public void apply() {
        PRIVATE_KEY = privateKey;
        OPEN_BASE_CODE = openBaseCode;
    }
}
