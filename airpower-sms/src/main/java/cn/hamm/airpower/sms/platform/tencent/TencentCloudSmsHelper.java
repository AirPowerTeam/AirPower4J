package cn.hamm.airpower.sms.platform.tencent;

import cn.hamm.airpower.core.exception.ServiceException;
import cn.hamm.airpower.sms.AbstractSmsFactory;
import cn.hamm.airpower.sms.SmsPlatform;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import com.tencentcloudapi.sms.v20210111.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20210111.models.SendSmsResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <h2>腾讯云短信平台</h2>
 *
 * @author Hamm.cn
 */
@SmsPlatform("TENCENT_CLOUD_SMS")
@Slf4j
public class TencentCloudSmsHelper extends AbstractSmsFactory {
    /**
     * 日志前缀
     */
    private static final String LOG_PREFIX = "[SMS][TENCENT_CLOUD] ";

    /**
     * 腾讯云短信配置
     */
    @Autowired
    private TencentCloudSmsConfig tencentCloudSmsConfig;

    /**
     * 发送短信
     *
     * @param templateCode 模板编号
     * @param signName     签名
     * @param phoneNumbers 手机号
     * @param map          参数
     */
    @Override
    protected void sendSms(String templateCode, String signName, @NotNull List<String> phoneNumbers, @NotNull Map<String, Object> map) {
        try {
            Credential credential = new Credential(tencentCloudSmsConfig.getSecretId(), tencentCloudSmsConfig.getSecretKey());
            ClientProfile clientProfile = createClientProfile();
            SmsClient client = new SmsClient(credential, tencentCloudSmsConfig.getRegion(), clientProfile);
            SendSmsRequest req = new SendSmsRequest();
            req.setSmsSdkAppId(tencentCloudSmsConfig.getTencentSmsAppId());
            req.setSignName(signName);
            req.setTemplateId(templateCode);

            // 模板参数的个数需要与 TemplateId 对应模板的变量个数保持一致，若无模板参数，则设置为空
            List<String> templateParamSet = new ArrayList<>();
            // 循环map，取出value塞到 templateParamSet 中
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                templateParamSet.add(entry.getValue().toString());
            }
            req.setTemplateParamSet(templateParamSet.toArray(new String[0]));
            String[] phoneNumberSet = phoneNumbers.toArray(new String[0]);
            // 判断没有 +86 的自动加上
            final String prefix = "+86";
            for (int i = 0; i < phoneNumberSet.length; i++) {
                if (!phoneNumberSet[i].startsWith(prefix)) {
                    //noinspection AlibabaStringConcat
                    phoneNumberSet[i] = prefix + phoneNumberSet[i];
                }
            }
            req.setPhoneNumberSet(phoneNumberSet);
            SendSmsResponse res = client.SendSms(req);
            log.error(LOG_PREFIX + "发送短信 {} {} {} {}", templateCode, signName, phoneNumbers, res);
            log.info(LOG_PREFIX + "发送成功");
        } catch (TencentCloudSDKException e) {
            log.error(LOG_PREFIX + "{}", e.getMessage(), e);
            throw new ServiceException("短信发送失败，请联系客服");
        }
    }

    /**
     * 创建客户端配置对象
     */
    private @NotNull ClientProfile createClientProfile() {
        ClientProfile clientProfile = new ClientProfile();
        /* SDK默认用TC3-HMAC-SHA256进行签名
         * 非必要请不要修改这个字段 */
        clientProfile.setSignMethod("HmacSHA256");
        clientProfile.setHttpProfile(createHttpProfile());
        return clientProfile;
    }

    /**
     * 创建HTTP请求配置对象
     */
    private @NotNull HttpProfile createHttpProfile() {
        HttpProfile httpProfile = new HttpProfile();
        httpProfile.setReqMethod("GET");
        httpProfile.setConnTimeout(10);
        httpProfile.setWriteTimeout(10);
        httpProfile.setReadTimeout(10);

        httpProfile.setEndpoint(tencentCloudSmsConfig.getEndpoint());
        return httpProfile;
    }
}