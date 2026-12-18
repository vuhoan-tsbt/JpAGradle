package com.example.saga.order.kafka;

import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.order.entity.OutboxEvent;
import com.example.saga.order.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Transactional Outbox Relay: polls PENDING outbox_events and publishes them reliably to Kafka.
 * Eliminates the dual-write problem between PostgreSQL and Kafka.
 */
@Component
public class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);
    private static final int MAX_RETRIES = 5;

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxRelayScheduler(
            OutboxEventRepository outboxRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void relayPendingEvents() {
        List<OutboxEvent> pending = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxEvent.Status.PENDING);
        if (pending.isEmpty()) {
            return;
        }

        for (OutboxEvent outbox : pending) {
            try {
                OrderCreatedEvent event = objectMapper.readValue(outbox.getPayload(), OrderCreatedEvent.class);
                kafkaTemplate.send(outbox.getTopic(), outbox.getAggregateId(), event).get(5, TimeUnit.SECONDS);
                outbox.markSent();
                outboxRepository.save(outbox);
                log.info("[OUTBOX-RELAY] Published {} for order {} to topic {}",
                        outbox.getEventType(), outbox.getAggregateId(), outbox.getTopic());
            } catch (Exception ex) {
                outbox.recordFailure(ex.getMessage(), MAX_RETRIES);
                outboxRepository.save(outbox);
                log.error("[OUTBOX-RELAY-ERROR] Failed to publish outbox {} (attempt {}/{}): {}",
                        outbox.getId(), outbox.getRetryCount(), MAX_RETRIES, ex.getMessage());
            }
        }
    }
}
