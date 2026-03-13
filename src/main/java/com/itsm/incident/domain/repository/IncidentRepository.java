package com.itsm.incident.domain.repository;

import com.itsm.incident.domain.model.Incident;
import com.itsm.incident.domain.model.IncidentStatus;
import com.itsm.incident.domain.model.Priority;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Domain-level repository port.
 * The actual implementation lives in the persistence adapter.
 */
public interface IncidentRepository {

    Incident save(Incident incident);

    Optional<Incident> findByIdAndTenantId(String incidentId, String tenantId);

    List<Incident> findByTenantId(String tenantId, int page, int size);

    List<Incident> findByTenantIdAndStatus(String tenantId, IncidentStatus status, int page, int size);

    List<Incident> findByTenantIdAndAssignedTo(String tenantId, String agentId);

    List<Incident> findSlaBreachingIncidents(String tenantId, LocalDateTime beforeTime);

    long countByTenantIdAndStatus(String tenantId, IncidentStatus status);

    void deleteByIdAndTenantId(String incidentId, String tenantId);
}
