package com.itsm.incident.adapter.out.messaging;

import com.itsm.incident.adapter.out.persistence.entity.OutboxEventEntity;
import com.itsm.incident.adapter.out.persistence.repository.OutboxJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled Outbox Relay
 *
 * Polls the incident_outbox table every 5 seconds and publishes
 * unprocessed events to Kafka. Marks entries as processed on success.
 * Retries up to 5 times before abandoning.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IncidentOutboxRelay {

    private final OutboxJpaRepository outboxJpaRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final int MAX_RETRY = 5;

    @Scheduled(fixedDelay = 5000) // every 5 seconds
    @Transactional
    public void relayOutboxEvents() {
        List<OutboxEventEntity> pending = outboxJpaRepository
                .findTop100ByProcessedFalseOrderByCreatedAtAsc();

        if (pending.isEmpty()) return;

        log.debug("[OutboxRelay] Processing {} pending outbox events", pending.size());

        for (OutboxEventEntity outbox : pending) {
            if (outbox.getRetryCount() >= MAX_RETRY) {
                log.error("[OutboxRelay] Max retries exceeded for outbox id={} eventType={} incidentId={}",
                        outbox.getId(), outbox.getEventType(), outbox.getIncidentId());
                outbox.setProcessed(true); // abandon to avoid blocking
                outbox.setProcessedAt(LocalDateTime.now());
                outboxJpaRepository.save(outbox);
                continue;
            }

            try {
                kafkaTemplate.send(
                        outbox.getKafkaTopic(),
                        outbox.getTenantId() + ":" + outbox.getIncidentId(),
                        outbox.getPayload()
                );
                outbox.setProcessed(true);
                outbox.setProcessedAt(LocalDateTime.now());
            } catch (Exception ex) {
                log.warn("[OutboxRelay] Failed to publish outbox id={}, retry={}: {}",
                        outbox.getId(), outbox.getRetryCount() + 1, ex.getMessage());
                outbox.setRetryCount(outbox.getRetryCount() + 1);
            }
            outboxJpaRepository.save(outbox);
        }
    }
}
