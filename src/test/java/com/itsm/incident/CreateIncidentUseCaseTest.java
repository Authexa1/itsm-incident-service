package com.itsm.incident.application.usecase;

import com.itsm.incident.adapter.out.feign.SlaServiceFeignClient;
import com.itsm.incident.adapter.out.feign.UserServiceFeignClient;
import com.itsm.incident.adapter.out.feign.dto.SlaResponse;
import com.itsm.incident.adapter.out.feign.dto.UserValidationResponse;
import com.itsm.incident.application.dto.CreateIncidentCommand;
import com.itsm.incident.application.dto.IncidentResponse;
import com.itsm.incident.application.port.out.IncidentEventPublisher;
import com.itsm.incident.domain.model.*;
import com.itsm.incident.domain.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateIncidentUseCaseTest {

    @Mock private IncidentRepository incidentRepository;
    @Mock private IncidentEventPublisher eventPublisher;
    @Mock private SlaServiceFeignClient slaServiceFeignClient;
    @Mock private UserServiceFeignClient userServiceFeignClient;

    @InjectMocks
    private CreateIncidentUseCaseImpl createIncidentUseCase;

    private CreateIncidentCommand command;

    @BeforeEach
    void setUp() {
        command = CreateIncidentCommand.builder()
                .tenantId("acme-corp")
                .title("Production DB down")
                .description("Primary database is unreachable")
                .priority(Priority.P1)
                .category(Category.DATABASE)
                .reportedBy("user-123")
                .affectedCiId("ci-db-prod-001")
                .build();
    }

    @Test
    void shouldCreateIncidentSuccessfully() {
        // Given
        when(userServiceFeignClient.validateUser(anyString(), anyString()))
                .thenReturn(UserValidationResponse.builder().userId("user-123").active(true).build());

        when(slaServiceFeignClient.resolveSlaPolicy(anyString(), anyString(), anyString()))
                .thenReturn(SlaResponse.builder()
                        .slaId("sla-p1")
                        .breachDeadline(LocalDateTime.now().plusHours(4))
                        .build());

        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(inv -> inv.getArgument(0)); // return as-is

        // When
        IncidentResponse response = createIncidentUseCase.createIncident(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getTenantId()).isEqualTo("acme-corp");
        assertThat(response.getTitle()).isEqualTo("Production DB down");
        assertThat(response.getStatus()).isEqualTo(IncidentStatus.NEW);
        assertThat(response.getPriority()).isEqualTo(Priority.P1);
        assertThat(response.getSlaId()).isEqualTo("sla-p1");
        assertThat(response.getIncidentId()).isNotBlank();

        verify(incidentRepository, times(1)).save(any(Incident.class));
    }

    @Test
    void shouldRejectInactiveUser() {
        // Given
        when(userServiceFeignClient.validateUser(anyString(), anyString()))
                .thenReturn(UserValidationResponse.builder().userId("user-123").active(false).build());

        // When / Then
        assertThatThrownBy(() -> createIncidentUseCase.createIncident(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inactive");

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void shouldContinueWhenSlaServiceUnavailable() {
        // Given
        when(userServiceFeignClient.validateUser(anyString(), anyString()))
                .thenReturn(UserValidationResponse.builder().userId("user-123").active(true).build());

        when(slaServiceFeignClient.resolveSlaPolicy(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("SLA service timeout"));

        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // When — should NOT throw, SLA is non-blocking
        IncidentResponse response = createIncidentUseCase.createIncident(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(IncidentStatus.NEW);
        assertThat(response.getSlaId()).isNull(); // no SLA attached
    }
}
