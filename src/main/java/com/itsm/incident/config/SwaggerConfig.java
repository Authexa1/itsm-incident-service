package com.itsm.incident.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger / OpenAPI 3 Configuration
 *
 * Access at: http://<host>:<port>/swagger-ui/index.html
 */
@Configuration
public class SwaggerConfig {

    @Value("${server.port:8081}")
    private int serverPort;

    @Value("${spring.application.name:incident-service}")
    private String appName;

    @Bean
    public OpenAPI incidentServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ITSM Incident Service API")
                        .description("""
                                **Production-grade ITSM Incident Management Microservice**
                                
                                This service manages the complete lifecycle of IT incidents:
                                - Create, assign, investigate, resolve, close incidents
                                - Multi-tenant isolation via tenantId path parameter
                                - SLA policy enforcement and breach tracking
                                - Event-driven architecture with Kafka integration
                                
                                **Authentication:** All endpoints require a valid JWT Bearer token.
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("ITSM Platform Team")
                                .email("platform@itsm.io"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://itsm.io/license"))
                )
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local Development"),
                        new Server().url("https://api.itsm.io/incident").description("Production")
                ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .name("bearerAuth")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token issued by Auth service. Format: Bearer <token>")
                        )
                );
    }
}
