package com.itsm.incident.application.usecase;

import com.itsm.incident.application.dto.IncidentListResponse;
import com.itsm.incident.application.dto.IncidentResponse;
import com.itsm.incident.application.port.in.GetIncidentUseCase;
import com.itsm.incident.domain.model.Incident;
import com.itsm.incident.domain.model.IncidentStatus;
import com.itsm.incident.domain.repository.IncidentRepository;
import com.itsm.incident.exception.IncidentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetIncidentUseCaseImpl implements GetIncidentUseCase {

    private final IncidentRepository incidentRepository;

    @Override
    @Transactional(readOnly = true)
    public IncidentResponse getById(String incidentId, String tenantId) {
        Incident incident = incidentRepository.findByIdAndTenantId(incidentId, tenantId)
                .orElseThrow(() -> new IncidentNotFoundException(
                        "Incident not found: " + incidentId));
        return toResponse(incident);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentListResponse listByTenant(String tenantId, int page, int size) {
        List<Incident> incidents = incidentRepository.findByTenantId(tenantId, page, size);
        long total = 0; // simplified; production would use count query
        return toListResponse(incidents, page, size, total);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentListResponse listByStatus(String tenantId, IncidentStatus status, int page, int size) {
        List<Incident> incidents = incidentRepository.findByTenantIdAndStatus(tenantId, status, page, size);
        long total = incidentRepository.countByTenantIdAndStatus(tenantId, status);
        return toListResponse(incidents, page, size, total);
    }

    private IncidentListResponse toListResponse(List<Incident> incidents, int page, int size, long total) {
        List<IncidentResponse> dtos = incidents.stream().map(this::toResponse).toList();
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        return IncidentListResponse.builder()
                .incidents(dtos)
                .page(page)
                .size(size)
                .totalElements(total)
                .totalPages(totalPages)
                .build();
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
                .affectedCiId(i.getAffectedCiId())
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
