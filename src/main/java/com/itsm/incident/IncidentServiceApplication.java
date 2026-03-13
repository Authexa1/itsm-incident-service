package com.itsm.incident;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ITSM Incident Service - Main Application Entry Point
 *
 * This service is responsible for the complete lifecycle management of IT incidents.
 * It follows Hexagonal Architecture (Ports & Adapters) pattern.
 *
 * Key Features:
 *  - Multi-tenant domain routing
 *  - Azure SQL (MS SQL Server) persistence with HikariCP pooling
 *  - Azure Cache for Redis (caching layer)
 *  - Azure Service Bus / Kafka event publishing
 *  - OpenFeign for inter-service communication (SLA, User, CMDB services)
 *  - Resilience4j circuit breakers
 *  - Swagger/OpenAPI documentation
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.itsm.incident.adapter.out.feign")
@EnableAsync
@EnableScheduling
public class IncidentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentServiceApplication.class, args);
    }
}
