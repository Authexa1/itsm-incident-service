package com.itsm.incident.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssignCommand {
    @NotBlank
    private String agentId;
    @NotBlank
    private String groupId;
}
