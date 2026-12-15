package cn.hamm.airpower.api.access;


import cn.hamm.airpower.core.access.AccessTokenUtil;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 访问拦截器抽象类
 *
 * @author Hamm.cn
 */
@Service
public abstract class AbstractAccessInterceptor {
    @Autowired
    private AccessConfig accessConfig;

    /**
     * 校验令牌
     *
     * @param accessToken 令牌
     * @return 已验证的令牌
     */
    public AccessTokenUtil.VerifiedToken verifiedToken(String accessToken) {
        return AccessTokenUtil.create().verify(accessToken, accessConfig.getAccessTokenSecret());
    }

    /**
     * 校验用户权限
     *
     * @param verifiedToken      已验证的令牌
     * @param permissionIdentity 权限标识
     */
    public abstract void checkUserPermission(
            AccessTokenUtil.@NotNull VerifiedToken verifiedToken,
            String permissionIdentity
    );
}
