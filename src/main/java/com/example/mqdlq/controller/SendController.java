package com.example.mqdlq.controller;

import com.example.mqdlq.dto.OrderDTO;
import com.example.mqdlq.outbox.OrderOutboxService;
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

    private final OrderOutboxService orderOutboxService;

    public SendController(OrderOutboxService orderOutboxService) {
        this.orderOutboxService = orderOutboxService;
    }

    @PostMapping("/order")
    public String sendOrder(@RequestBody OrderDTO order) {
        long outboxId = orderOutboxService.enqueueOrder(order);
        return "queued(outboxId=" + outboxId + ")";
    }
}
