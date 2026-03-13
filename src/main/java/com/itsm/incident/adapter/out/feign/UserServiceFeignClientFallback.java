package com.itsm.incident.adapter.out.feign;

import com.itsm.incident.adapter.out.feign.dto.UserValidationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserServiceFeignClientFallback implements UserServiceFeignClient {

    @Override
    public UserValidationResponse validateUser(String tenantId, String userId) {
        log.warn("[Fallback] UserService unavailable for tenant={}. Assuming user active.", tenantId);
        // In production you may want to FAIL rather than assume active
        return UserValidationResponse.builder()
                .userId(userId)
                .active(true) // permissive fallback — adjust per business policy
                .build();
    }
}
