package com.itsm.incident.adapter.out.feign;

import com.itsm.incident.adapter.out.feign.dto.UserValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "user-service",
    fallback = UserServiceFeignClientFallback.class
)
public interface UserServiceFeignClient {

    @GetMapping("/api/v1/tenants/{tenantId}/users/validate")
    UserValidationResponse validateUser(
            @PathVariable("tenantId") String tenantId,
            @RequestParam("userId") String userId
    );
}
