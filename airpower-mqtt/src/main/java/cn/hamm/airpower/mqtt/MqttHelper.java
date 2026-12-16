package cn.hamm.airpower.mqtt;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;
import java.util.UUID;

/**
 * <h2>MQTT 助手类</h2>
 *
 * @author Hamm.cn
 */
@Configuration
@Slf4j
public class MqttHelper {
    /**
     * 消息投递等待上限（毫秒）
     *
     * @apiNote 无超时等待会在 Broker 失联时永久挂住业务线程
     */
    private static final long PUBLISH_TIMEOUT_MILLIS = 10_000;

    /**
     * 最大在途消息数
     */
    private static final int MAX_IN_FLIGHT = 100;

    @Autowired
    private MqttConfig mqttConfig;

    /**
     * 创建 MQTT 客户端
     *
     * @return 配置
     * @throws MqttException 异常
     */
    public @NotNull MqttClient createClient() throws MqttException {
        return createClient(UUID.randomUUID().toString());
    }

    /**
     * 创建 MQTT 客户端
     *
     * @param id 客户端 {@code ID}
     * @return 配置
     * @throws MqttException 异常
     */
    public @NotNull MqttClient createClient(String id) throws MqttException {
        MqttClient mqttClient = new MqttClient(
                "tcp://" + mqttConfig.getHost() + ":" + mqttConfig.getPort(),
                id,
                new MemoryPersistence()
        );
        mqttClient.connect(createOption());
        return mqttClient;
    }

    /**
     * 创建配置
     *
     * @return 配置
     */
    private @NotNull MqttConnectOptions createOption() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(false);
        options.setUserName(mqttConfig.getUser());
        String pass = mqttConfig.getPass();
        if (Objects.nonNull(pass) && !pass.isEmpty()) {
            options.setPassword(pass.toCharArray());
        }
        options.setConnectionTimeout(30);
        options.setKeepAliveInterval(10);
        // 断线后由 Paho 自动重连，避免连接丢失后无人恢复
        options.setAutomaticReconnect(true);
        options.setMaxInflight(MAX_IN_FLIGHT);
        return options;
    }

    /**
     * 发送消息
     *
     * @param topic   主题
     * @param message 消息内容
     */
    public void publish(@NotNull String topic, @NotNull String message) throws MqttException {
        log.info("MQTT 发送消息：{} {}", topic, message);
        try (MqttClient client = createClient()) {
            MqttMessage mqttMessage = new MqttMessage();
            mqttMessage.setPayload(message.getBytes());
            mqttMessage.setQos(0);
            MqttTopic mqttTopic = client.getTopic(topic);
            MqttDeliveryToken token;
            token = mqttTopic.publish(mqttMessage);
            token.waitForCompletion(PUBLISH_TIMEOUT_MILLIS);
            client.disconnect();
        }
    }
}
