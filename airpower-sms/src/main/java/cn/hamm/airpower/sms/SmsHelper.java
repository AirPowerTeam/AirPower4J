package cn.hamm.airpower.sms;

import cn.hamm.airpower.core.exception.ServiceException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Contract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <h2>短信平台注册与获取</h2>
 * 启动时收集容器中所有 {@link SmsPlatform} 实现，按平台标识建索引，供业务侧按标识取用。
 *
 * @author Hamm.cn
 */
@Slf4j
@Component
public class SmsHelper {
    /**
     * 短信平台列表
     * key 为 {@link SmsPlatform#value()} 指定的平台标识。
     */
    private final Map<String, AbstractSmsFactory> platforms = new HashMap<>();

    /**
     * 短信配置
     */
    @Autowired
    private SmsConfig smsConfig;

    /**
     * 容器中所有短信平台实例
     */
    @Autowired
    private List<AbstractSmsFactory> allPlatforms;

    /**
     * 获取默认的短信平台
     *
     * @return 短信平台
     */
    @Contract(pure = true)
    public AbstractSmsFactory getPlatform() {
        String defaultPlatform = smsConfig.getDefaultPlatform();

        return getPlatform(defaultPlatform);
    }

    /**
     * 通过平台标识获取短信平台
     *
     * @param key 平台标识
     * @return 短信平台
     * @apiNote 标识不存在时抛异常
     */
    public AbstractSmsFactory getPlatform(String key) {
        AbstractSmsFactory platform = platforms.get(key);
        if (Objects.isNull(platform)) {
            throw new ServiceException("暂未支持的短信平台 " + key);
        }
        return platform;
    }

    /**
     * 注册所有标记了 {@link SmsPlatform} 的短信平台
     *
     * @apiNote 标识重复直接抛异常，避免启动后不确定落到哪个平台
     */
    @PostConstruct
    private void registerPlatforms() {
        platforms.clear();
        for (AbstractSmsFactory platform : allPlatforms) {
            SmsPlatform annotation = platform.getClass().getAnnotation(SmsPlatform.class);
            if (Objects.isNull(annotation)) {
                continue;
            }
            String key = annotation.value();
            AbstractSmsFactory exists = platforms.put(key, platform);
            if (Objects.nonNull(exists)) {
                throw new ServiceException(
                        "短信平台 key 重复: " + key +
                                " (" + exists.getClass().getName() +
                                " 和 " + platform.getClass().getName() + ")"
                );
            }
        }
        log.info("已注册 {} 个短信平台: {}", platforms.size(), platforms.keySet());
    }

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     */
    public void sendSmsCode(String phone, String code, String templateCode, String signName) {
        Map<String, Object> map = new HashMap<>(1);
        map.put("code", code);
        getPlatform().sendSms(templateCode, signName, List.of(phone), map);
    }
}
