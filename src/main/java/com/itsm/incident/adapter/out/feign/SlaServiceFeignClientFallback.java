package com.itsm.incident.adapter.out.feign;

import com.itsm.incident.adapter.out.feign.dto.SlaResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Fallback for SLA service — returns a default SLA when service is unavailable.
 * Non-blocking: incident creation continues even if SLA service is down.
 */
@Slf4j
@Component
public class SlaServiceFeignClientFallback implements SlaServiceFeignClient {

    @Override
    public SlaResponse resolveSlaPolicy(String tenantId, String priority, String category) {
        log.warn("[Fallback] SlaService unavailable for tenant={} priority={}. Using default SLA.", tenantId, priority);
        return SlaResponse.builder()
                .slaId("DEFAULT-SLA")
                .breachDeadline(LocalDateTime.now().plusHours(24)) // default 24hr breach window
                .build();
    }
}
