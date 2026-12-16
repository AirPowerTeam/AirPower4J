package cn.hamm.airpower.cookie;

import jakarta.servlet.http.Cookie;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <h2> Cookie 助手</h2>
 *
 * @author Hamm.cn
 */
@Component
public class CookieHelper {
    /**
     * 默认路径
     */
    public static final String DEFAULT_PATH = "/";

    @Autowired
    private CookieConfig cookieConfig;

    /**
     * 获取一个  Cookie
     *
     * @param key   Cookie 键
     * @param value Cookie 值
     * @return Cookie
     * @see CookieConfig
     */
    public final @NotNull Cookie getCookie(String key, String value) {
        Cookie cookie = new Cookie(key, value);
        cookie.setHttpOnly(cookieConfig.isCookieHttpOnly());
        cookie.setMaxAge(cookieConfig.getCookieMaxAge());
        cookie.setSecure(cookieConfig.isCookieSecurity());
        cookie.setPath(cookieConfig.getCookiePath());
        // Servlet 6.1 起 Cookie 支持自定义属性，显式下发 SameSite 阻断跨站携带（P2-24）
        String sameSite = cookieConfig.getCookieSameSite();
        if (sameSite != null && !sameSite.isEmpty()) {
            cookie.setAttribute("SameSite", sameSite);
        }
        return cookie;
    }

    /**
     * 获取一个身份验证的  Cookie
     *
     * @param value 身份串的值
     * @return Cookie
     * @see CookieConfig
     */
    public final @NotNull Cookie getAuthorizeCookie(String value) {
        return getCookie(cookieConfig.getAuthCookieName(), value);
    }
}
