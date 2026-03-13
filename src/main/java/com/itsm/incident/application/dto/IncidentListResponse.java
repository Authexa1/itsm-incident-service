package com.itsm.incident.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class IncidentListResponse {
    private List<IncidentResponse> incidents;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
