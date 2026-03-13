package com.itsm.incident.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResolveCommand {
    @NotBlank(message = "Resolution note is required")
    private String resolutionNote;
}
