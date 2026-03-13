package com.itsm.incident.adapter.in.rest;

import com.itsm.incident.domain.model.Category;
import com.itsm.incident.domain.model.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request body for creating a new incident")
public class CreateIncidentRequest {

    @NotBlank
    @Schema(description = "Short title of the incident", example = "Production DB connection failure")
    private String title;

    @NotBlank
    @Schema(description = "Detailed description of the issue")
    private String description;

    @NotNull
    @Schema(description = "Incident priority", example = "P1")
    private Priority priority;

    @NotNull
    @Schema(description = "Category classification", example = "DATABASE")
    private Category category;

    @NotBlank
    @Schema(description = "User ID of the reporter")
    private String reportedBy;

    @Schema(description = "CMDB Configuration Item ID (optional)")
    private String affectedCiId;
}
