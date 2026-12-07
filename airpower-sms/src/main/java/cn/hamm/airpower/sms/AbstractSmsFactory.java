package cn.hamm.airpower.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <h2>短信平台基类</h2>
 *
 * @author Hamm.cn
 */
@Service
@Slf4j
public abstract class AbstractSmsFactory {
    /**
     * 获取短信平台键
     *
     * @return 短信平台键
     * @apiNote 读取类上的 {@link SmsPlatform#value()} 注解值
     */
    public final String getKey() {
        SmsPlatform annotation = getClass().getAnnotation(SmsPlatform.class);
        if (Objects.isNull(annotation)) {
            throw new RuntimeException(getClass().getName() + " 未标记 @SmsPlatform 注解");
        }
        return annotation.value();
    }

    /**
     * 发送短信
     *
     * @param templateCode 模板编号
     * @param signName     签名
     * @param phoneNumbers 手机号
     * @param map          参数
     */
    protected abstract void sendSms(String templateCode, String signName, List<String> phoneNumbers, Map<String, Object> map);
}
