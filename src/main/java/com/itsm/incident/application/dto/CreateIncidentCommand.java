package com.itsm.incident.application.dto;

import com.itsm.incident.domain.model.Category;
import com.itsm.incident.domain.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateIncidentCommand {
    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Priority is required")
    private Priority priority;

    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "Reported by (userId) is required")
    private String reportedBy;

    private String affectedCiId;   // Optional - CMDB CI reference
}
