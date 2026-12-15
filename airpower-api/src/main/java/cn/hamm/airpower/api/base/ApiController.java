package cn.hamm.airpower.api.base;

import cn.hamm.airpower.api.access.AccessConfig;
import cn.hamm.airpower.core.StringUtil;
import cn.hamm.airpower.core.access.AccessTokenUtil;
import cn.hamm.airpower.core.exception.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * <h2>API 控制器基类</h2>
 * 供控制器继承，提供当前登录用户的身份获取能力。
 *
 * @author Hamm.cn
 */
@Controller
public class ApiController {
    /**
     * 当前登录用户 ID 的 request 属性名
     */
    public static final String CURRENT_USER_ID = "CURRENT_USER_ID";

    @Autowired
    protected AccessConfig accessConfig;

    @Autowired
    protected  ApiConfig apiConfig;

    @Autowired
    protected HttpServletRequest request;

    /**
     * 获取当前登录用户的信息
     *
     * @return 用户 ID
     */
    protected final long getCurrentUserId() {
        Object attr = request.getAttribute(CURRENT_USER_ID);
        if (attr != null) {
            return Long.parseLong(attr.toString());
        }
        return getCurrentUserVerifiedToken().getPayloadId();
    }

    /**
     * 获取当前登录用户已验证的令牌
     *
     * @return 已验证的令牌
     * @apiNote 先取请求参数再取请求头，两处都取不到时 {@code AccessTokenUtil} 会直接抛异常
     */
    protected final AccessTokenUtil.VerifiedToken getCurrentUserVerifiedToken() {
        String authorizeHeader = accessConfig.getAuthorizeHeader();
        String accessToken = request.getParameter(authorizeHeader);
        if (StringUtil.isEmpty(accessToken)) {
            accessToken = request.getHeader(accessConfig.getAuthorizeHeader());
        }
        if (StringUtil.isEmpty(accessToken)) {
            throw new ServiceException("身份令牌缺失，请先登录后再操作");
        }
        return AccessTokenUtil.create().verify(
                accessToken,
                accessConfig.getAccessTokenSecret()
        );
    }
}
