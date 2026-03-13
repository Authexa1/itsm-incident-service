package com.itsm.incident.adapter.in.rest;

import com.itsm.incident.application.dto.*;
import com.itsm.incident.application.port.in.*;
import com.itsm.incident.domain.model.IncidentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Inbound REST Adapter — exposes HTTP API for Incident management.
 *
 * Base path: /api/v1/tenants/{tenantId}/incidents
 *
 * All endpoints require a valid JWT Bearer token.
 * Tenant isolation is enforced at the service layer via tenantId path variable.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/incidents")
@RequiredArgsConstructor
@Tag(name = "Incident Management", description = "APIs for ITSM Incident lifecycle management")
@SecurityRequirement(name = "bearerAuth")
public class IncidentController {

    private final CreateIncidentUseCase createIncidentUseCase;
    private final GetIncidentUseCase getIncidentUseCase;
    private final UpdateIncidentUseCase updateIncidentUseCase;

    // ── CREATE ────────────────────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'END_USER')")
    @Operation(summary = "Create a new incident",
               description = "Creates an incident, resolves SLA policy, and publishes incident.created event")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Incident created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<IncidentResponse> createIncident(
            @Parameter(description = "Tenant domain ID", required = true)
            @PathVariable String tenantId,
            @Valid @RequestBody CreateIncidentRequest request) {

        log.info("REST POST /incidents - tenantId={} priority={}", tenantId, request.getPriority());

        CreateIncidentCommand command = CreateIncidentCommand.builder()
                .tenantId(tenantId)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .category(request.getCategory())
                .reportedBy(request.getReportedBy())
                .affectedCiId(request.getAffectedCiId())
                .build();

        IncidentResponse response = createIncidentUseCase.createIncident(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────────

    @GetMapping("/{incidentId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'END_USER')")
    @Operation(summary = "Get incident by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Incident found"),
        @ApiResponse(responseCode = "404", description = "Incident not found")
    })
    public ResponseEntity<IncidentResponse> getIncident(
            @PathVariable String tenantId,
            @PathVariable String incidentId) {

        return ResponseEntity.ok(getIncidentUseCase.getById(incidentId, tenantId));
    }

    // ── LIST ──────────────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "List incidents for tenant with pagination")
    public ResponseEntity<IncidentListResponse> listIncidents(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(getIncidentUseCase.listByTenant(tenantId, page, size));
    }

    @GetMapping("/by-status/{status}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "List incidents by status")
    public ResponseEntity<IncidentListResponse> listByStatus(
            @PathVariable String tenantId,
            @PathVariable IncidentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(getIncidentUseCase.listByStatus(tenantId, status, page, size));
    }

    // ── ASSIGN ────────────────────────────────────────────────────────────────

    @PatchMapping("/{incidentId}/assign")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Assign incident to an agent/group")
    public ResponseEntity<IncidentResponse> assignIncident(
            @PathVariable String tenantId,
            @PathVariable String incidentId,
            @Valid @RequestBody AssignCommand command) {

        return ResponseEntity.ok(updateIncidentUseCase.assignIncident(incidentId, tenantId, command));
    }

    // ── START PROGRESS ────────────────────────────────────────────────────────

    @PatchMapping("/{incidentId}/start-progress")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Mark incident as In Progress")
    public ResponseEntity<IncidentResponse> startProgress(
            @PathVariable String tenantId,
            @PathVariable String incidentId) {

        return ResponseEntity.ok(updateIncidentUseCase.startProgress(incidentId, tenantId));
    }

    // ── RESOLVE ───────────────────────────────────────────────────────────────

    @PatchMapping("/{incidentId}/resolve")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Resolve an incident")
    public ResponseEntity<IncidentResponse> resolveIncident(
            @PathVariable String tenantId,
            @PathVariable String incidentId,
            @Valid @RequestBody ResolveCommand command) {

        return ResponseEntity.ok(updateIncidentUseCase.resolveIncident(incidentId, tenantId, command));
    }

    // ── CLOSE ─────────────────────────────────────────────────────────────────

    @PatchMapping("/{incidentId}/close")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'END_USER')")
    @Operation(summary = "Close a resolved incident")
    public ResponseEntity<IncidentResponse> closeIncident(
            @PathVariable String tenantId,
            @PathVariable String incidentId) {

        return ResponseEntity.ok(updateIncidentUseCase.closeIncident(incidentId, tenantId));
    }

    // ── REOPEN ────────────────────────────────────────────────────────────────

    @PatchMapping("/{incidentId}/reopen")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'END_USER')")
    @Operation(summary = "Reopen a resolved or closed incident")
    public ResponseEntity<IncidentResponse> reopenIncident(
            @PathVariable String tenantId,
            @PathVariable String incidentId,
            @RequestParam String reason) {

        return ResponseEntity.ok(updateIncidentUseCase.reopenIncident(incidentId, tenantId, reason));
    }

    // ── CANCEL ────────────────────────────────────────────────────────────────

    @DeleteMapping("/{incidentId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Cancel/delete an incident (Admin only)")
    public ResponseEntity<IncidentResponse> cancelIncident(
            @PathVariable String tenantId,
            @PathVariable String incidentId,
            @RequestParam String reason) {

        return ResponseEntity.ok(updateIncidentUseCase.cancelIncident(incidentId, tenantId, reason));
    }
}
