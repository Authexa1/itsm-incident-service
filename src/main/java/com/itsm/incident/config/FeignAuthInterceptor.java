package com.itsm.incident.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Propagates JWT Bearer token and distributed tracing headers
 * from incoming requests to all downstream Feign calls.
 */
@Slf4j
@Component
public class FeignAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();

            // Forward JWT
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                template.header("Authorization", authHeader);
            }

            // Forward distributed tracing headers (Zipkin/Sleuth/OpenTelemetry)
            forwardHeader(template, request, "X-B3-TraceId");
            forwardHeader(template, request, "X-B3-SpanId");
            forwardHeader(template, request, "X-B3-ParentSpanId");
            forwardHeader(template, request, "traceparent");

            // Forward tenant context
            forwardHeader(template, request, "X-Tenant-ID");
        }
    }

    private void forwardHeader(RequestTemplate template, HttpServletRequest request, String headerName) {
        String value = request.getHeader(headerName);
        if (value != null) {
            template.header(headerName, value);
        }
    }
}
