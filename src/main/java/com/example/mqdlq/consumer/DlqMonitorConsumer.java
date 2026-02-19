package com.example.mqdlq.consumer;

import com.example.mqdlq.config.RabbitConfig;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.io.IOException;

/**
 * 死信队列监控消费者：记录失败消息，便于告警（邮件/钉钉可在此扩展）
 */
@Component
public class DlqMonitorConsumer {

    private static final Logger log = LoggerFactory.getLogger(DlqMonitorConsumer.class);

    @RabbitListener(queues = RabbitConfig.DLX_QUEUE)
    public void handleDlqMessage(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String enc = message.getMessageProperties().getContentEncoding();
        String body = new String(message.getBody(), enc != null ? enc : StandardCharsets.UTF_8.name());

        log.warn("[DLQ] 死信消息 - deliveryTag={}, body={}, headers={}",
                deliveryTag, body, message.getMessageProperties().getHeaders());

        // 这里可扩展：发送钉钉/邮件告警
        // dingTalkService.sendAlert("MQ死信: " + body);

        channel.basicAck(deliveryTag, false);
    }
}
