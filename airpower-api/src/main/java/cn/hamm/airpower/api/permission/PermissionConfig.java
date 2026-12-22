package cn.hamm.airpower.api.permission;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * <h2>类级方法权限例外配置</h2>
 *
 * @author Hamm.cn
 * @apiNote 框架接口方法被 {@code final} 化后子控制器无法重写，方法上的 {@link Permission}
 * 注解也随之无法声明；本注解在「类」上按方法名声明权限例外，作为方法级注解的替代。
 * 方法自身的 {@link Permission} 注解优先级高于本注解。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface PermissionConfig {
    /**
     * 需要登录但不校验角色授权的方法名列表（等效于方法上 {@code @Permission(authorize = false)}）
     */
    String[] authorizeFalse() default {};

    /**
     * 完全免登录的方法名列表（等效于方法上 {@code @Permission(login = false)}）
     */
    String[] loginFalse() default {};
}
