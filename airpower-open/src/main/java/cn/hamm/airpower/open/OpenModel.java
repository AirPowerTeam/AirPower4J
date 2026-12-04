package cn.hamm.airpower.open;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <h2>开放平台请求模型</h2>
 *
 * @author Hamm.cn
 */
@Data
@Accessors(chain = true)
public class OpenModel {
    /**
     * AppKey
     */
    private String appKey;

    /**
     * 请求负载
     */
    private String payload;

    /**
     * 签名字符串
     */
    private String signature;
}
