package com.itsm.incident.adapter.out.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.incident.adapter.out.persistence.entity.IncidentEntity;
import com.itsm.incident.adapter.out.persistence.entity.OutboxEventEntity;
import com.itsm.incident.adapter.out.persistence.mapper.IncidentEntityMapper;
import com.itsm.incident.adapter.out.persistence.repository.IncidentJpaRepository;
import com.itsm.incident.adapter.out.persistence.repository.OutboxJpaRepository;
import com.itsm.incident.domain.model.Incident;
import com.itsm.incident.domain.model.IncidentStatus;
import com.itsm.incident.domain.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Outbound Persistence Adapter
 *
 * Implements:
 *  - Azure SQL (MS SQL Server) via JPA + HikariCP
 *  - Azure Cache for Redis (cache-aside pattern)
 *  - Transactional Outbox (writes OutboxEventEntity in same transaction)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IncidentPersistenceAdapter implements IncidentRepository {

    private final IncidentJpaRepository jpaRepository;
    private final OutboxJpaRepository outboxJpaRepository;
    private final IncidentEntityMapper mapper;
    private final ObjectMapper objectMapper;

    private static final String INCIDENT_CACHE = "incidents";

    @Override
    @Transactional
    @CacheEvict(value = INCIDENT_CACHE, key = "#incident.tenantId + ':' + #incident.incidentId")
    public Incident save(Incident incident) {
        IncidentEntity entity = mapper.toEntity(incident);
        IncidentEntity saved = jpaRepository.save(entity);

        // Write Transactional Outbox entry in the SAME transaction
        incident.pullDomainEvents().forEach(event -> writeOutboxEntry(incident, event));

        log.debug("[Persistence] Incident saved: id={} status={}", saved.getIncidentId(), saved.getStatus());
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = INCIDENT_CACHE, key = "#tenantId + ':' + #incidentId")
    public Optional<Incident> findByIdAndTenantId(String incidentId, String tenantId) {
        return jpaRepository.findByIncidentIdAndTenantId(incidentId, tenantId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incident> findByTenantId(String tenantId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<IncidentEntity> result = jpaRepository.findByTenantId(tenantId, pageRequest);
        return result.stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incident> findByTenantIdAndStatus(String tenantId, IncidentStatus status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return jpaRepository.findByTenantIdAndStatus(tenantId, status, pageRequest)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incident> findByTenantIdAndAssignedTo(String tenantId, String agentId) {
        return jpaRepository.findByTenantIdAndAssignedTo(tenantId, agentId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incident> findSlaBreachingIncidents(String tenantId, LocalDateTime beforeTime) {
        return jpaRepository.findSlaBreachingIncidents(tenantId, beforeTime)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByTenantIdAndStatus(String tenantId, IncidentStatus status) {
        return jpaRepository.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    @Transactional
    @CacheEvict(value = INCIDENT_CACHE, key = "#tenantId + ':' + #incidentId")
    public void deleteByIdAndTenantId(String incidentId, String tenantId) {
        jpaRepository.deleteById(incidentId);
    }

    private void writeOutboxEntry(Incident incident, Object event) {
        try {
            String eventType = event.getClass().getSimpleName();
            String topic = resolveKafkaTopic(eventType);
            String payload = objectMapper.writeValueAsString(event);

            OutboxEventEntity outbox = OutboxEventEntity.builder()
                    .incidentId(incident.getIncidentId())
                    .tenantId(incident.getTenantId())
                    .eventType(eventType)
                    .kafkaTopic(topic)
                    .payload(payload)
                    .processed(false)
                    .createdAt(LocalDateTime.now())
                    .retryCount(0)
                    .build();

            outboxJpaRepository.save(outbox);
        } catch (Exception ex) {
            log.error("[Outbox] Failed to write outbox entry for event: {}", event.getClass().getSimpleName(), ex);
            throw new RuntimeException("Outbox write failed - rolling back transaction", ex);
        }
    }

    private String resolveKafkaTopic(String eventType) {
        return switch (eventType) {
            case "IncidentCreatedEvent"       -> "incident.created";
            case "IncidentStatusChangedEvent" -> "incident.status.changed";
            default                           -> "incident.events";
        };
    }
}
