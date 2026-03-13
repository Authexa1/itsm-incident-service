package com.itsm.incident.application.port.in;

import com.itsm.incident.application.dto.*;

public interface UpdateIncidentUseCase {
    IncidentResponse assignIncident(String incidentId, String tenantId, AssignCommand command);
    IncidentResponse resolveIncident(String incidentId, String tenantId, ResolveCommand command);
    IncidentResponse closeIncident(String incidentId, String tenantId);
    IncidentResponse reopenIncident(String incidentId, String tenantId, String reason);
    IncidentResponse cancelIncident(String incidentId, String tenantId, String reason);
    IncidentResponse startProgress(String incidentId, String tenantId);
}
