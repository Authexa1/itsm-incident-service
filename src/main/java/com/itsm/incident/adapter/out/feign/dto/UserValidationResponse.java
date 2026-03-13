package com.itsm.incident.adapter.out.feign.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserValidationResponse {
    private String userId;
    private String email;
    private String fullName;
    private boolean active;
    private String role;
}
