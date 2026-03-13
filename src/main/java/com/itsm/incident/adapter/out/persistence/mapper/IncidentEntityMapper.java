package com.itsm.incident.adapter.out.persistence.mapper;

import com.itsm.incident.adapter.out.persistence.entity.IncidentEntity;
import com.itsm.incident.domain.model.Incident;
import com.itsm.incident.domain.model.*;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * MapStruct mapper between domain Incident aggregate and JPA IncidentEntity.
 *
 * Note: Domain aggregate uses factory/private constructor,
 * so we reconstruct via a reconstitute method.
 */
@Mapper(componentModel = "spring")
public interface IncidentEntityMapper {

    default IncidentEntity toEntity(Incident incident) {
        if (incident == null) return null;
        return IncidentEntity.builder()
                .incidentId(incident.getIncidentId())
                .tenantId(incident.getTenantId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .status(incident.getStatus())
                .priority(incident.getPriority())
                .category(incident.getCategory())
                .reportedBy(incident.getReportedBy())
                .assignedTo(incident.getAssignedTo())
                .assignedGroup(incident.getAssignedGroup())
                .affectedCiId(incident.getAffectedCiId())
                .slaId(incident.getSlaId())
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .resolvedAt(incident.getResolvedAt())
                .closedAt(incident.getClosedAt())
                .slaBreachAt(incident.getSlaBreachAt())
                .resolutionNote(incident.getResolutionNote())
                .reopenCount(incident.getReopenCount())
                .build();
    }

    default Incident toDomain(IncidentEntity entity) {
        if (entity == null) return null;
        // Reconstitute domain aggregate from persistence (bypasses factory validation)
        return IncidentReconstituter.from(entity);
    }
}
