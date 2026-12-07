package cn.hamm.airpower.sms;

import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * <h2>短信平台注解</h2>
 * 标记一个类为短信平台，被标记的实例会被自动注册到 {@link SmsHelper} 中。
 *
 * @author Hamm.cn
 */
@Target(TYPE)
@Retention(RUNTIME)
@Inherited
@Documented
@Component
public @interface SmsPlatform {
    /**
     * 平台唯一标识
     *
     * @apiNote 同一容器内不可重复，重复会导致 {@link SmsHelper} 启动失败
     */
    String value();
}
