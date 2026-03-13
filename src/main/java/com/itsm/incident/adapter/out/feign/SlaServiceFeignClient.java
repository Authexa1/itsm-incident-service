package com.itsm.incident.adapter.out.feign;

import com.itsm.incident.adapter.out.feign.dto.SlaResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client for SLA Service
 * Circuit breaker: if SLA service is down, returns a default SLA (non-blocking)
 */
@FeignClient(
    name = "sla-service",
    fallback = SlaServiceFeignClientFallback.class
)
public interface SlaServiceFeignClient {

    @GetMapping("/api/v1/tenants/{tenantId}/sla/resolve")
    @CircuitBreaker(name = "slaService")
    SlaResponse resolveSlaPolicy(
            @PathVariable("tenantId") String tenantId,
            @RequestParam("priority") String priority,
            @RequestParam("category") String category
    );
}
