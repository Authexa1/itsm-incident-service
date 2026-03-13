package com.itsm.incident.application.usecase;

import com.itsm.incident.application.dto.*;
import com.itsm.incident.application.port.in.UpdateIncidentUseCase;
import com.itsm.incident.application.port.out.IncidentEventPublisher;
import com.itsm.incident.domain.model.Incident;
import com.itsm.incident.domain.repository.IncidentRepository;
import com.itsm.incident.exception.IncidentNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateIncidentUseCaseImpl implements UpdateIncidentUseCase {

    private final IncidentRepository incidentRepository;
    private final IncidentEventPublisher eventPublisher;

    @Override
    @Transactional
    public IncidentResponse assignIncident(String incidentId, String tenantId, AssignCommand command) {
        Incident incident = loadOrThrow(incidentId, tenantId);
        incident.assign(command.getAgentId(), command.getGroupId());
        return saveAndPublish(incident);
    }

    @Override
    @Transactional
    public IncidentResponse resolveIncident(String incidentId, String tenantId, ResolveCommand command) {
        Incident incident = loadOrThrow(incidentId, tenantId);
        incident.resolve(command.getResolutionNote());
        return saveAndPublish(incident);
    }

    @Override
    @Transactional
    public IncidentResponse closeIncident(String incidentId, String tenantId) {
        Incident incident = loadOrThrow(incidentId, tenantId);
        incident.close();
        return saveAndPublish(incident);
    }

    @Override
    @Transactional
    public IncidentResponse reopenIncident(String incidentId, String tenantId, String reason) {
        Incident incident = loadOrThrow(incidentId, tenantId);
        incident.reopen(reason);
        return saveAndPublish(incident);
    }

    @Override
    @Transactional
    public IncidentResponse cancelIncident(String incidentId, String tenantId, String reason) {
        Incident incident = loadOrThrow(incidentId, tenantId);
        incident.cancel(reason);
        return saveAndPublish(incident);
    }

    @Override
    @Transactional
    public IncidentResponse startProgress(String incidentId, String tenantId) {
        Incident incident = loadOrThrow(incidentId, tenantId);
        incident.startProgress();
        return saveAndPublish(incident);
    }

    private Incident loadOrThrow(String incidentId, String tenantId) {
        return incidentRepository.findByIdAndTenantId(incidentId, tenantId)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "Incident not found: " + incidentId + " for tenant: " + tenantId));
    }

    private IncidentResponse saveAndPublish(Incident incident) {
        Incident saved = incidentRepository.save(incident);
        saved.pullDomainEvents().forEach(event -> {
            if (event instanceof com.itsm.incident.domain.event.IncidentStatusChangedEvent e) {
                eventPublisher.publishIncidentStatusChanged(e.getIncidentId(), e.getTenantId(), e);
            }
        });
        return toResponse(saved);
    }

    private IncidentResponse toResponse(Incident i) {
        return IncidentResponse.builder()
                .incidentId(i.getIncidentId())
                .tenantId(i.getTenantId())
                .title(i.getTitle())
                .description(i.getDescription())
                .status(i.getStatus())
                .priority(i.getPriority())
                .category(i.getCategory())
                .reportedBy(i.getReportedBy())
                .assignedTo(i.getAssignedTo())
                .assignedGroup(i.getAssignedGroup())
                .slaId(i.getSlaId())
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .resolvedAt(i.getResolvedAt())
                .closedAt(i.getClosedAt())
                .slaBreachAt(i.getSlaBreachAt())
                .slaBreached(i.isSlaBreached())
                .resolutionNote(i.getResolutionNote())
                .reopenCount(i.getReopenCount())
                .build();
    }
}
