package com.itsm.incident.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.incident.application.port.out.IncidentEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Outbound Kafka Adapter — publishes incident domain events.
 *
 * Topics:
 *   incident.created         → consumed by: SLA, Notification, Assignment services
 *   incident.status.changed  → consumed by: Notification, Reporting, SLA services
 *   incident.sla.breached    → consumed by: Notification, Escalation services
 *
 * Pattern: Transactional Outbox — events are written to DB outbox first,
 * then this publisher is called by the IncidentOutboxRelay scheduler.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaIncidentEventPublisher implements IncidentEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String TOPIC_CREATED        = "incident.created";
    private static final String TOPIC_STATUS_CHANGED = "incident.status.changed";
    private static final String TOPIC_SLA_BREACHED   = "incident.sla.breached";

    @Override
    public void publishIncidentCreated(String incidentId, String tenantId, Object payload) {
        publish(TOPIC_CREATED, buildKey(tenantId, incidentId), payload);
    }

    @Override
    public void publishIncidentStatusChanged(String incidentId, String tenantId, Object payload) {
        publish(TOPIC_STATUS_CHANGED, buildKey(tenantId, incidentId), payload);
    }

    @Override
    public void publishSlaBreached(String incidentId, String tenantId, Object payload) {
        publish(TOPIC_SLA_BREACHED, buildKey(tenantId, incidentId), payload);
    }

    private void publish(String topic, String key, Object payload) {
        try {
            // Enrich payload with metadata envelope
            Map<String, Object> envelope = Map.of(
                    "eventId",   java.util.UUID.randomUUID().toString(),
                    "topic",     topic,
                    "timestamp", java.time.Instant.now().toString(),
                    "payload",   payload
            );
            String json = objectMapper.writeValueAsString(envelope);

            CompletableFuture<SendResult<String, String>> future =
                    kafkaTemplate.send(topic, key, json);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("[Kafka] Failed to publish to topic={} key={}: {}", topic, key, ex.getMessage());
                } else {
                    log.debug("[Kafka] Published to topic={} partition={} offset={}",
                            topic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.error("[Kafka] Serialization error for topic={}: {}", topic, e.getMessage());
            throw new RuntimeException("Kafka publish failed", e);
        }
    }

    private String buildKey(String tenantId, String incidentId) {
        // Partition key: tenantId ensures all events for a tenant land on the same partition
        return tenantId + ":" + incidentId;
    }
}
