package com.itsm.incident.adapter.out.feign.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlaResponse {
    private String slaId;
    private String slaName;
    private int responseTimeMinutes;
    private int resolutionTimeHours;
    private LocalDateTime breachDeadline;
}
