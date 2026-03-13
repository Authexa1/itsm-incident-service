package com.itsm.incident.adapter.out.persistence.entity;

import com.itsm.incident.domain.model.Category;
import com.itsm.incident.domain.model.IncidentStatus;
import com.itsm.incident.domain.model.Priority;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.time.LocalDateTime;

/**
 * JPA Entity — maps Incident aggregate to Azure SQL (MS SQL Server) table.
 *
 * Multi-tenancy: tenant_id column with Hibernate filter for row-level isolation.
 * Table: incidents (schema per tenant or shared with RLS)
 */
@Entity
@Table(
    name = "incidents",
    indexes = {
        @Index(name = "idx_incidents_tenant_id",     columnList = "tenant_id"),
        @Index(name = "idx_incidents_status",        columnList = "status"),
        @Index(name = "idx_incidents_assigned_to",   columnList = "assigned_to"),
        @Index(name = "idx_incidents_sla_breach",    columnList = "sla_breach_at"),
        @Index(name = "idx_incidents_created_at",    columnList = "created_at DESC")
    }
)
@FilterDef(
    name = "tenantFilter",
    parameters = @ParamDef(name = "tenantId", type = String.class)
)
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentEntity {

    @Id
    @Column(name = "incident_id", nullable = false, length = 36)
    private String incidentId;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IncidentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 5)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private Category category;

    @Column(name = "reported_by", nullable = false, length = 100)
    private String reportedBy;

    @Column(name = "assigned_to", length = 100)
    private String assignedTo;

    @Column(name = "assigned_group", length = 100)
    private String assignedGroup;

    @Column(name = "affected_ci_id", length = 100)
    private String affectedCiId;

    @Column(name = "sla_id", length = 100)
    private String slaId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "sla_breach_at")
    private LocalDateTime slaBreachAt;

    @Column(name = "resolution_note", columnDefinition = "NVARCHAR(MAX)")
    private String resolutionNote;

    @Column(name = "reopen_count", nullable = false)
    private int reopenCount;

    @Version
    @Column(name = "version")
    private Long version; // Optimistic locking for concurrent updates
}
