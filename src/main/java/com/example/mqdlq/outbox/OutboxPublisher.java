package com.example.mqdlq.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxMessageMapper outboxMessageMapper;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(OutboxMessageMapper outboxMessageMapper, RabbitTemplate rabbitTemplate) {
        this.outboxMessageMapper = outboxMessageMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay-ms:2000}")
    public void publishDueMessages() {
        List<OutboxMessage> due = outboxMessageMapper.fetchDue(100);
        if (due.isEmpty()) {
            return;
        }

        for (OutboxMessage msg : due) {
            if (outboxMessageMapper.markSending(msg.getId()) != 1) {
                continue;
            }

            try {
                rabbitTemplate.convertAndSend(msg.getExchangeName(), msg.getRoutingKey(), msg.getPayload());
                outboxMessageMapper.markSent(msg.getId());
                log.info("[OUTBOX] sent id={}, aggregateType={}, aggregateId={}", msg.getId(), msg.getAggregateType(), msg.getAggregateId());
            } catch (Exception e) {
                LocalDateTime nextRetryAt = LocalDateTime.now().plus(backoff(msg.getRetryCount() == null ? 0 : msg.getRetryCount()));
                String err = safeError(e);
                outboxMessageMapper.markFailed(msg.getId(), err, nextRetryAt);
                log.warn("[OUTBOX] failed id={}, will retry at {}, err={}", msg.getId(), nextRetryAt, err);
            }
        }
    }

    private static Duration backoff(int retryCount) {
        long seconds = Math.min(60, (long) Math.pow(2, Math.min(retryCount, 6)));
        return Duration.ofSeconds(seconds);
    }

    private static String safeError(Exception e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) {
            msg = e.getClass().getSimpleName();
        }
        return msg.length() > 1900 ? msg.substring(0, 1900) : msg;
    }
}

