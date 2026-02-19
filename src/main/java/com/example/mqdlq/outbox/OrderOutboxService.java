package com.example.mqdlq.outbox;

import com.alibaba.fastjson2.JSON;
import com.example.mqdlq.config.RabbitConfig;
import com.example.mqdlq.dto.OrderDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderOutboxService {

    private final OutboxMessageMapper outboxMessageMapper;

    public OrderOutboxService(OutboxMessageMapper outboxMessageMapper) {
        this.outboxMessageMapper = outboxMessageMapper;
    }

    @Transactional
    public long enqueueOrder(OrderDTO order) {
        String aggregateId = order != null ? order.getOrderId() : null;
        String payload = JSON.toJSONString(order);

        OutboxMessage msg = new OutboxMessage();
        msg.setAggregateType("ORDER");
        msg.setAggregateId(aggregateId);
        msg.setExchangeName(RabbitConfig.BUSINESS_EXCHANGE);
        msg.setRoutingKey(RabbitConfig.BUSINESS_ROUTING_KEY);
        msg.setPayload(payload);
        msg.setStatus(OutboxStatus.PENDING);
        msg.setRetryCount(0);
        msg.setNextRetryAt(LocalDateTime.now());

        outboxMessageMapper.insert(msg);
        return msg.getId();
    }
}

