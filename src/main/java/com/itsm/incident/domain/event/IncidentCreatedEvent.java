package com.itsm.incident.domain.event;

import com.itsm.incident.domain.model.Category;
import com.itsm.incident.domain.model.Priority;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor
public class IncidentCreatedEvent {
    private final String incidentId;
    private final String tenantId;
    private final Priority priority;
    private final Category category;
    private final String reportedBy;
    private final LocalDateTime occurredAt;
}
