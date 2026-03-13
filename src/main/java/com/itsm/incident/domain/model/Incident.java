package com.itsm.incident.domain.model;

import com.itsm.incident.domain.event.IncidentCreatedEvent;
import com.itsm.incident.domain.event.IncidentStatusChangedEvent;
import com.itsm.incident.exception.InvalidIncidentStateException;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Incident Aggregate Root — Domain Model
 *
 * State Machine:
 *   NEW → ASSIGNED → IN_PROGRESS → PENDING → RESOLVED → CLOSED
 *                                           ↗ (re-open)
 *                        CANCELLED (from any non-terminal state)
 */
@Getter
public class Incident {

    private final String incidentId;
    private final String tenantId;
    private String title;
    private String description;
    private IncidentStatus status;
    private Priority priority;
    private Category category;
    private String reportedBy;        // userId
    private String assignedTo;        // agentId (nullable)
    private String assignedGroup;
    private String affectedCiId;      // CMDB Configuration Item ID
    private String slaId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private LocalDateTime slaBreachAt;
    private String resolutionNote;
    private int reopenCount;
    private final List<Object> domainEvents = new ArrayList<>();

    // ── Factory Method ─────────────────────────────────────────────────────────

    public static Incident create(
            String tenantId,
            String title,
            String description,
            Priority priority,
            Category category,
            String reportedBy,
            String affectedCiId
    ) {
        Incident incident = new Incident(
                UUID.randomUUID().toString(),
                tenantId,
                title,
                description,
                IncidentStatus.NEW,
                priority,
                category,
                reportedBy,
                affectedCiId
        );
        incident.domainEvents.add(new IncidentCreatedEvent(
                incident.incidentId,
                incident.tenantId,
                incident.priority,
                incident.category,
                incident.reportedBy,
                incident.createdAt
        ));
        return incident;
    }

    private Incident(
            String incidentId,
            String tenantId,
            String title,
            String description,
            IncidentStatus status,
            Priority priority,
            Category category,
            String reportedBy,
            String affectedCiId
    ) {
        this.incidentId = incidentId;
        this.tenantId = tenantId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.category = category;
        this.reportedBy = reportedBy;
        this.affectedCiId = affectedCiId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // ── State Machine Transitions ───────────────────────────────────────────────

    public void assign(String agentId, String groupId) {
        validateTransition(IncidentStatus.ASSIGNED);
        this.assignedTo = agentId;
        this.assignedGroup = groupId;
        this.status = IncidentStatus.ASSIGNED;
        this.updatedAt = LocalDateTime.now();
        raiseStatusChangedEvent(IncidentStatus.NEW, IncidentStatus.ASSIGNED);
    }

    public void startProgress() {
        validateTransition(IncidentStatus.IN_PROGRESS);
        this.status = IncidentStatus.IN_PROGRESS;
        this.updatedAt = LocalDateTime.now();
        raiseStatusChangedEvent(IncidentStatus.ASSIGNED, IncidentStatus.IN_PROGRESS);
    }

    public void putOnPending(String reason) {
        validateTransition(IncidentStatus.PENDING);
        this.status = IncidentStatus.PENDING;
        this.updatedAt = LocalDateTime.now();
    }

    public void resolve(String resolutionNote) {
        validateTransition(IncidentStatus.RESOLVED);
        this.resolutionNote = resolutionNote;
        this.status = IncidentStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        raiseStatusChangedEvent(IncidentStatus.IN_PROGRESS, IncidentStatus.RESOLVED);
    }

    public void close() {
        validateTransition(IncidentStatus.CLOSED);
        this.status = IncidentStatus.CLOSED;
        this.closedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        raiseStatusChangedEvent(IncidentStatus.RESOLVED, IncidentStatus.CLOSED);
    }

    public void reopen(String reason) {
        if (status != IncidentStatus.RESOLVED && status != IncidentStatus.CLOSED) {
            throw new InvalidIncidentStateException(
                    "Cannot reopen incident in status: " + status);
        }
        this.status = IncidentStatus.IN_PROGRESS;
        this.reopenCount++;
        this.resolvedAt = null;
        this.closedAt = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel(String reason) {
        if (status == IncidentStatus.CLOSED || status == IncidentStatus.CANCELLED) {
            throw new InvalidIncidentStateException(
                    "Cannot cancel incident already in status: " + status);
        }
        this.status = IncidentStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    // ── Business Rules ──────────────────────────────────────────────────────────

    public boolean isSlaBreached() {
        return slaBreachAt != null && LocalDateTime.now().isAfter(slaBreachAt)
                && status != IncidentStatus.RESOLVED && status != IncidentStatus.CLOSED;
    }

    public boolean isHighPriority() {
        return priority == Priority.P1 || priority == Priority.P2;
    }

    public void setSlaBreachTime(LocalDateTime slaBreachAt) {
        this.slaId = slaId;
        this.slaBreachAt = slaBreachAt;
        this.updatedAt = LocalDateTime.now();
    }

    public void setSlaId(String slaId) {
        this.slaId = slaId;
    }

    // ── Helpers ─────────────────────────────────────────────────────────────────

    private void validateTransition(IncidentStatus targetStatus) {
        if (!status.canTransitionTo(targetStatus)) {
            throw new InvalidIncidentStateException(
                    "Invalid transition from " + status + " to " + targetStatus);
        }
    }

    private void raiseStatusChangedEvent(IncidentStatus from, IncidentStatus to) {
        domainEvents.add(new IncidentStatusChangedEvent(
                this.incidentId, this.tenantId, from, to, LocalDateTime.now()
        ));
    }

    public List<Object> pullDomainEvents() {
        List<Object> events = Collections.unmodifiableList(new ArrayList<>(domainEvents));
        domainEvents.clear();
        return events;
    }
}
