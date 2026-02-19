package com.example.mqdlq.controller;

import com.example.mqdlq.config.RabbitConfig;
import com.example.mqdlq.dto.OrderDTO;
import com.alibaba.fastjson2.JSON;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试用：向业务队列发送订单消息（可构造不同 orderId 触发不同异常分支）
 */
@RestController
@RequestMapping("/send")
public class SendController {

    private final RabbitTemplate rabbitTemplate;

    public SendController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/order")
    public String sendOrder(@RequestBody OrderDTO order) {
        String json = JSON.toJSONString(order);
        rabbitTemplate.convertAndSend(RabbitConfig.BUSINESS_EXCHANGE, RabbitConfig.BUSINESS_ROUTING_KEY, json);
        return "sent: " + json;
    }
}
