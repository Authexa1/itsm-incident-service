package com.itsm.incident.adapter.out.persistence.repository;

import com.itsm.incident.adapter.out.persistence.entity.IncidentEntity;
import com.itsm.incident.domain.model.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentJpaRepository extends JpaRepository<IncidentEntity, String> {

    Optional<IncidentEntity> findByIncidentIdAndTenantId(String incidentId, String tenantId);

    Page<IncidentEntity> findByTenantId(String tenantId, Pageable pageable);

    Page<IncidentEntity> findByTenantIdAndStatus(String tenantId, IncidentStatus status, Pageable pageable);

    List<IncidentEntity> findByTenantIdAndAssignedTo(String tenantId, String assignedTo);

    long countByTenantIdAndStatus(String tenantId, IncidentStatus status);

    @Query("""
            SELECT i FROM IncidentEntity i
            WHERE i.tenantId = :tenantId
              AND i.slaBreachAt <= :beforeTime
              AND i.status NOT IN ('RESOLVED', 'CLOSED', 'CANCELLED')
            ORDER BY i.slaBreachAt ASC
            """)
    List<IncidentEntity> findSlaBreachingIncidents(
            @Param("tenantId") String tenantId,
            @Param("beforeTime") LocalDateTime beforeTime);
}
