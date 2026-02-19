package com.example.mqdlq.consumer;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.example.mqdlq.config.RabbitConfig;
import com.example.mqdlq.dto.OrderDTO;
import com.example.mqdlq.exception.BusinessCheckException;
import com.example.mqdlq.exception.DuplicateKeyException;
import com.example.mqdlq.service.OrderService;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.io.IOException;

/**
 * 订单消费者：按异常类型执行 basicAck / basicNack，配合 Spring Retry 与死信队列
 */
@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final OrderService orderService;

    public OrderConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = RabbitConfig.BUSINESS_QUEUE)
    public void handleMessage(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            String encoding = message.getMessageProperties().getContentEncoding();
            String payload = new String(message.getBody(), encoding != null ? encoding : StandardCharsets.UTF_8.name());
            OrderDTO order = JSON.parseObject(payload, OrderDTO.class);

            orderService.process(order);

            log.info("消息处理成功, deliveryTag={}", deliveryTag);
            channel.basicAck(deliveryTag, false);

        } catch (JSONException e) {
            // 数据格式错误 - 毒消息，不重试，进死信
            log.error("消息格式错误，拒绝重试，转入死信队列: {}", e.getMessage());
            channel.basicNack(deliveryTag, false, false);

        } catch (DuplicateKeyException e) {
            // 幂等拦截 - 视为成功
            log.warn("重复消费消息，已忽略: {}", e.getMessage());
            channel.basicAck(deliveryTag, false);

        } catch (BusinessCheckException e) {
            // 业务校验失败 - 进死信
            log.warn("业务校验失败: {}", e.getMessage());
            channel.basicNack(deliveryTag, false, false);

        } catch (Exception e) {
            // 暂时性异常 或 系统异常：由 Spring Retry 重试，耗尽后 Nack 进死信
            log.error("处理消息异常，将重试或进入死信: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
