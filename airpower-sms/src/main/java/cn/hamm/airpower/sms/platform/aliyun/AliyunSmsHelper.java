package cn.hamm.airpower.sms.platform.aliyun;

import cn.hamm.airpower.core.Json;
import cn.hamm.airpower.core.exception.ServiceException;
import cn.hamm.airpower.sms.AbstractSmsFactory;
import cn.hamm.airpower.sms.SmsPlatform;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.dysmsapi20170525.models.SendSmsResponseBody;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <h2>阿里云短信平台</h2>
 *
 * @author Hamm.cn
 */
@SmsPlatform("ALIYUN_SMS")
@Slf4j
public class AliyunSmsHelper extends AbstractSmsFactory {
    /**
     * 短信发送成功
     */
    private static final String SMS_SUCCESS = "OK";

    /**
     * 手机号分隔符
     */
    private static final String PHONE_SPLIT = ",";

    /**
     * 日志前缀
     */
    private static final String LOG_PREFIX = "[SMS][ALIYUN] ";

    /**
     * 阿里云短信配置
     */
    @Autowired
    private AliyunSmsConfig aliyunSmsConfig;

    /**
     * 复用的短信客户端
     *
     * @apiNote 阿里云 Client 线程安全且持有连接池，每次 new 会导致句柄与线程堆积；
     * volatile 配合双重检查锁保证只初始化一次
     */
    private volatile Client smsClient;

    /**
     * 获取复用的短信客户端
     *
     * @return Client
     */
    private @NotNull Client getSmsClient() {
        Client client = smsClient;
        if (Objects.isNull(client)) {
            synchronized (this) {
                client = smsClient;
                if (Objects.isNull(client)) {
                    Config config = new Config()
                            .setAccessKeyId(aliyunSmsConfig.getAccessKeyId())
                            .setAccessKeySecret(aliyunSmsConfig.getAccessKeySecret())
                            .setConnectTimeout(5000)
                            // 补读超时，防止运营商挂起连接时长期占用业务线程
                            .setReadTimeout(5000);
                    config.endpoint = aliyunSmsConfig.getEndpoint();
                    try {
                        client = new Client(config);
                    } catch (Exception e) {
                        log.error(LOG_PREFIX + "获取短信客户端失败", e);
                        throw new ServiceException("短信客户端初始化失败", e);
                    }
                    smsClient = client;
                }
            }
        }
        return client;
    }

    /**
     * 发送短信
     *
     * @param templateCode 模板编号
     * @param signName     签名
     * @param phoneNumbers 手机号
     * @param map          参数
     */
    @Override
    protected void sendSms(String templateCode, String signName, List<String> phoneNumbers, Map<String, Object> map) {
        Client client = getSmsClient();
        SendSmsRequest sendSmsRequest = new SendSmsRequest()
                .setPhoneNumbers(String.join(PHONE_SPLIT, phoneNumbers))
                .setTemplateCode(templateCode)
                .setTemplateParam(Json.toString(map))
                .setSignName(signName);
        try {
            SendSmsResponse response = client.sendSmsWithOptions(sendSmsRequest, new RuntimeOptions());
            SendSmsResponseBody body = response.getBody();
            log.info(LOG_PREFIX + "发送短信 {} {} {} {}", templateCode, signName, phoneNumbers, body);
            if (SMS_SUCCESS.equalsIgnoreCase(body.code)) {
                log.info(LOG_PREFIX + "发送成功");
                return;
            }
            log.error(LOG_PREFIX + "发送失败 {}", body.message);
        } catch (Exception e) {
            log.error(LOG_PREFIX + "发送失败 {}", e.getMessage(), e);
        }
        throw new ServiceException("短信发送失败，请联系客服");
    }
}