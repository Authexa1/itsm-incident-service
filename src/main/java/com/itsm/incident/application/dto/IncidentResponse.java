package com.itsm.incident.application.dto;

import com.itsm.incident.domain.model.Category;
import com.itsm.incident.domain.model.IncidentStatus;
import com.itsm.incident.domain.model.Priority;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class IncidentResponse {
    private String incidentId;
    private String tenantId;
    private String title;
    private String description;
    private IncidentStatus status;
    private Priority priority;
    private Category category;
    private String reportedBy;
    private String assignedTo;
    private String assignedGroup;
    private String affectedCiId;
    private String slaId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private LocalDateTime slaBreachAt;
    private boolean slaBreached;
    private String resolutionNote;
    private int reopenCount;
}
