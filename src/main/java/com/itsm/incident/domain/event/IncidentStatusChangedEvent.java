package com.itsm.incident.domain.event;

import com.itsm.incident.domain.model.IncidentStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor
public class IncidentStatusChangedEvent {
    private final String incidentId;
    private final String tenantId;
    private final IncidentStatus fromStatus;
    private final IncidentStatus toStatus;
    private final LocalDateTime occurredAt;
}
