package com.itsm.incident.application.port.in;

import com.itsm.incident.application.dto.IncidentResponse;
import com.itsm.incident.application.dto.IncidentListResponse;
import com.itsm.incident.domain.model.IncidentStatus;

public interface GetIncidentUseCase {
    IncidentResponse getById(String incidentId, String tenantId);
    IncidentListResponse listByTenant(String tenantId, int page, int size);
    IncidentListResponse listByStatus(String tenantId, IncidentStatus status, int page, int size);
}
