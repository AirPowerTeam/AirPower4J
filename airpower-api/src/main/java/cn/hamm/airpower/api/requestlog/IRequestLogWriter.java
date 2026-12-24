package cn.hamm.airpower.api.requestlog;

/**
 * <h2>请求日志写入接口</h2>
 *
 * @author Hamm.cn
 * @apiNote 由业务侧实现并注册为 Spring Bean；{@link RequestLogCollector} 负责拼装
 * {@link RequestLogData} 并异步调用本接口，实现类只需提供持久化逻辑，
 * 无需关心请求缓存、响应读取与异常兜底
 */
public interface IRequestLogWriter {
    /**
     * 写入一条请求日志
     *
     * @param data 采集到的请求日志数据
     */
    void write(RequestLogData data);
}
