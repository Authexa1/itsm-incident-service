package com.itsm.incident.application.port.in;

import com.itsm.incident.application.dto.CreateIncidentCommand;
import com.itsm.incident.application.dto.IncidentResponse;

/**
 * Inbound port — defines what the application can do
 */
public interface CreateIncidentUseCase {
    IncidentResponse createIncident(CreateIncidentCommand command);
}
