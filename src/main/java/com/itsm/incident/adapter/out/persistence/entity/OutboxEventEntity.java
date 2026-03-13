package com.itsm.incident.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Transactional Outbox Table — guarantees at-least-once event delivery.
 *
 * Written in same DB transaction as the incident save.
 * A scheduled IncidentOutboxRelay picks up pending rows and publishes to Kafka.
 */
@Entity
@Table(
    name = "incident_outbox",
    indexes = {
        @Index(name = "idx_outbox_processed", columnList = "processed, created_at"),
        @Index(name = "idx_outbox_tenant",    columnList = "tenant_id")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_id", nullable = false, length = 36)
    private String incidentId;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;     // e.g. incident.created, incident.status.changed

    @Column(name = "kafka_topic", nullable = false, length = 200)
    private String kafkaTopic;

    @Column(name = "payload", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String payload;       // JSON serialized event

    @Column(name = "processed", nullable = false)
    private boolean processed;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;
}
