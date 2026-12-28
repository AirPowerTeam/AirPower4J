package cn.hamm.airpower.api.requestlog;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <h2>请求日志数据</h2>
 *
 * @author Hamm.cn
 * @apiNote 由 {@link RequestLogCollector} 从请求与响应中拼装，交给 {@link IRequestLogWriter} 持久化；
 * 纯数据载体，不依赖任何业务实体
 */
@Data
@Accessors(chain = true)
public class RequestLogData {
    /** 接口名称（控制器类 {@code @Description} - 处理方法 {@code @Description}，读不到时为 {@code null}） */
    private String name;

    /** 请求 URL */
    private String url;

    /** 请求方法 */
    private String method;

    /** 来源 IP */
    private String ip;

    /** TraceID */
    private String traceId;

    /** 登录用户 ID，未登录时为 {@code null} */
    private Long userId;

    /** 设备类型英文标识（见 {@code UserAgentDevice}） */
    private String device;

    /** 浏览器英文标识（见 {@code BrowserType}） */
    private String browser;

    /** 操作系统 */
    private String os;

    /** 耗时（毫秒） */
    private Integer duration;

    /** 请求头键值序列化文本 */
    private String requestHeaders;

    /** 请求包体 */
    private String requestBody;

    /** 响应包体 */
    private String responseBody;
}
