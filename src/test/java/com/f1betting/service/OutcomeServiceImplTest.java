package com.f1betting.service;

import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.modules.outcome.application.command.OutcomeCommand;
import com.f1betting.modules.outcome.application.dto.OutcomeDTO;
import com.f1betting.modules.outcome.application.service.OutcomeServiceImpl;
import com.f1betting.modules.outcome.domain.Outcome;
import com.f1betting.modules.outcome.ports.outgoing.OutcomeRepositoryPort;
import com.f1betting.shared.events.OutcomeRegisteredEvent;
import com.f1betting.shared.exceptions.DriverNotFoundException;
import com.f1betting.shared.exceptions.OutcomeAlreadyExistsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutcomeServiceImplTest {

    @Mock
    private OutcomeRepositoryPort outcomeRepositoryPort;
    @Mock
    private EventProviderPort eventProviderPort;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OutcomeServiceImpl outcomeService;

    @Test
    void registerOutcomeSuccessfullyReturnsDTO() {
        OutcomeCommand command = new OutcomeCommand("session-1", "driver-1");
        when(outcomeRepositoryPort.existsBySessionId("session-1")).thenReturn(false);
        when(eventProviderPort.findDrivers("session-1"))
                .thenReturn(List.of(new Driver("driver-1", "Max Verstappen")));

        OutcomeDTO result = outcomeService.registerOutcome(command);

        assertThat(result.sessionId()).isEqualTo("session-1");
        assertThat(result.winnerDriverId()).isEqualTo("driver-1");
        assertThat(result.processedAt()).isNotNull();
        verify(outcomeRepositoryPort).save(any(Outcome.class));
    }

    @Test
    void registerOutcomePublishesEvent() {
        OutcomeCommand command = new OutcomeCommand("session-1", "driver-1");
        when(outcomeRepositoryPort.existsBySessionId("session-1")).thenReturn(false);
        when(eventProviderPort.findDrivers("session-1"))
                .thenReturn(List.of(new Driver("driver-1", "Max Verstappen")));

        outcomeService.registerOutcome(command);

        ArgumentCaptor<OutcomeRegisteredEvent> captor = ArgumentCaptor.forClass(OutcomeRegisteredEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().sessionId()).isEqualTo("session-1");
        assertThat(captor.getValue().winnerDriverId()).isEqualTo("driver-1");
    }

    @Test
    void registerOutcomeThrowsWhenSessionAlreadyHasOutcome() {
        when(outcomeRepositoryPort.existsBySessionId("session-1")).thenReturn(true);

        assertThatThrownBy(() -> outcomeService.registerOutcome(new OutcomeCommand("session-1", "driver-1")))
                .isInstanceOf(OutcomeAlreadyExistsException.class)
                .hasMessageContaining("session-1");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void registerOutcomeThrowsWhenDriverNotInSession() {
        when(outcomeRepositoryPort.existsBySessionId("session-1")).thenReturn(false);
        when(eventProviderPort.findDrivers("session-1"))
                .thenReturn(List.of(new Driver("driver-99", "Other Driver")));

        assertThatThrownBy(() -> outcomeService.registerOutcome(new OutcomeCommand("session-1", "driver-1")))
                .isInstanceOf(DriverNotFoundException.class)
                .hasMessageContaining("driver-1");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void isSessionClosedReturnsTrueWhenOutcomeExists() {
        when(outcomeRepositoryPort.existsBySessionId("session-1")).thenReturn(true);
        assertThat(outcomeService.isSessionClosed("session-1")).isTrue();
    }

    @Test
    void isSessionClosedReturnsFalseWhenNoOutcome() {
        when(outcomeRepositoryPort.existsBySessionId("session-1")).thenReturn(false);
        assertThat(outcomeService.isSessionClosed("session-1")).isFalse();
    }
}

