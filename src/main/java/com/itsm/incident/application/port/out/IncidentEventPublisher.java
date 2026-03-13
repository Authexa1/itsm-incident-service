package com.itsm.incident.application.port.out;

/**
 * Outbound port for publishing domain events to Kafka / Azure Service Bus
 */
public interface IncidentEventPublisher {

    void publishIncidentCreated(String incidentId, String tenantId, Object payload);

    void publishIncidentStatusChanged(String incidentId, String tenantId, Object payload);

    void publishSlaBreached(String incidentId, String tenantId, Object payload);
}
