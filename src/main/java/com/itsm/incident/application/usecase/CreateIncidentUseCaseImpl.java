package com.itsm.incident.application.usecase;

import com.itsm.incident.application.dto.CreateIncidentCommand;
import com.itsm.incident.application.dto.IncidentResponse;
import com.itsm.incident.application.port.in.CreateIncidentUseCase;
import com.itsm.incident.application.port.out.IncidentEventPublisher;
import com.itsm.incident.domain.model.Incident;
import com.itsm.incident.domain.repository.IncidentRepository;
import com.itsm.incident.adapter.out.feign.SlaServiceFeignClient;
import com.itsm.incident.adapter.out.feign.UserServiceFeignClient;
import com.itsm.incident.adapter.out.feign.dto.SlaResponse;
import com.itsm.incident.adapter.out.feign.dto.UserValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service — orchestrates the incident creation flow.
 *
 * Flow:
 *  1. Validate user exists via UserService (Feign)
 *  2. Create Incident domain object (aggregate root)
 *  3. Resolve SLA policy via SlaService (Feign)
 *  4. Persist incident to Azure SQL (via repository)
 *  5. Publish domain events to Kafka
 *  6. Return response DTO
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateIncidentUseCaseImpl implements CreateIncidentUseCase {

    private final IncidentRepository incidentRepository;
    private final IncidentEventPublisher eventPublisher;
    private final SlaServiceFeignClient slaServiceFeignClient;
    private final UserServiceFeignClient userServiceFeignClient;

    @Override
    @Transactional
    public IncidentResponse createIncident(CreateIncidentCommand command) {
        log.info("[Incident] Creating incident for tenant={} priority={} by user={}",
                command.getTenantId(), command.getPriority(), command.getReportedBy());

        // Step 1: Validate reporter exists
        UserValidationResponse user = userServiceFeignClient
                .validateUser(command.getTenantId(), command.getReportedBy());
        if (!user.isActive()) {
            throw new IllegalArgumentException("Reporter user is inactive or does not exist: " + command.getReportedBy());
        }

        // Step 2: Create domain aggregate
        Incident incident = Incident.create(
                command.getTenantId(),
                command.getTitle(),
                command.getDescription(),
                command.getPriority(),
                command.getCategory(),
                command.getReportedBy(),
                command.getAffectedCiId()
        );

        // Step 3: Resolve SLA policy and attach breach time
        try {
            SlaResponse sla = slaServiceFeignClient.resolveSlaPolicy(
                    command.getTenantId(), command.getPriority().name(), command.getCategory().name());
            incident.setSlaId(sla.getSlaId());
            incident.setSlaBreachTime(sla.getBreachDeadline());
            log.debug("[Incident] SLA resolved: slaId={} breachAt={}", sla.getSlaId(), sla.getBreachDeadline());
        } catch (Exception ex) {
            // SLA resolution failure is non-blocking; log and continue
            log.warn("[Incident] SLA resolution failed for tenant={}, continuing without SLA: {}", command.getTenantId(), ex.getMessage());
        }

        // Step 4: Persist (also writes outbox row within same transaction)
        Incident saved = incidentRepository.save(incident);
        log.info("[Incident] Incident persisted: incidentId={}", saved.getIncidentId());

        // Step 5: Publish events to Kafka (via Transactional Outbox pattern)
        saved.pullDomainEvents().forEach(event -> {
            if (event instanceof com.itsm.incident.domain.event.IncidentCreatedEvent e) {
                eventPublisher.publishIncidentCreated(e.getIncidentId(), e.getTenantId(), e);
            }
        });

        // Step 6: Build and return response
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
                .affectedCiId(i.getAffectedCiId())
                .slaId(i.getSlaId())
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .slaBreachAt(i.getSlaBreachAt())
                .slaBreached(i.isSlaBreached())
                .build();
    }
}
