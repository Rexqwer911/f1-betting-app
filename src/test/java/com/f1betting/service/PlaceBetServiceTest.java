package com.f1betting.service;

import com.f1betting.modules.betting.application.command.PlaceBetCommand;
import com.f1betting.modules.betting.application.dto.BetDTO;
import com.f1betting.modules.betting.application.service.PlaceBetService;
import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.modules.events.ports.outgoing.OddsCalculationPort;
import com.f1betting.modules.outcome.application.usecase.OutcomeService;
import com.f1betting.modules.user.application.usecase.DebitUserUseCase;
import com.f1betting.shared.exceptions.DriverNotFoundException;
import com.f1betting.shared.exceptions.SessionAlreadyClosedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceBetServiceTest {

    @Mock
    private BetRepositoryPort betRepositoryPort;
    @Mock
    private EventProviderPort eventProviderPort;
    @Mock
    private OddsCalculationPort oddsCalculationPort;
    @Mock
    private OutcomeService outcomeService;
    @Mock
    private DebitUserUseCase debitUserUseCase;

    @InjectMocks
    private PlaceBetService placeBetService;

    private PlaceBetCommand validCommand() {
        return new PlaceBetCommand(1L, "session-1", "driver-1", new BigDecimal("10.00"));
    }

    /** Имитирует установку id базой данных при вызове save() */
    private void stubSaveWithId(long id) {
        doAnswer(invocation -> {
            Bet bet = invocation.getArgument(0);
            ReflectionTestUtils.setField(bet, "id", id);
            return null;
        }).when(betRepositoryPort).save(any(Bet.class));
    }

    @Test
    void placeBetSuccessfullyReturnsBetDTO() {
        stubSaveWithId(1L);
        when(outcomeService.isSessionClosed("session-1")).thenReturn(false);
        when(eventProviderPort.findDrivers("session-1"))
                .thenReturn(List.of(new Driver("driver-1", "Max Verstappen")));
        when(oddsCalculationPort.generateOdds("driver-1", "session-1")).thenReturn(5);

        BetDTO result = placeBetService.placeBet(validCommand());

        assertThat(result.userId()).isEqualTo(1L);
        assertThat(result.sessionId()).isEqualTo("session-1");
        assertThat(result.driverId()).isEqualTo("driver-1");
        assertThat(result.odds()).isEqualTo(5);
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("10.00"));
        verify(betRepositoryPort).save(any(Bet.class));
        verify(debitUserUseCase).debitUser(any());
    }

    @Test
    void placeBetThrowsWhenSessionAlreadyClosed() {
        when(outcomeService.isSessionClosed("session-1")).thenReturn(true);

        assertThatThrownBy(() -> placeBetService.placeBet(validCommand()))
                .isInstanceOf(SessionAlreadyClosedException.class)
                .hasMessageContaining("session-1");

        verifyNoInteractions(betRepositoryPort, debitUserUseCase);
    }

    @Test
    void placeBetThrowsWhenDriverNotInSession() {
        when(outcomeService.isSessionClosed("session-1")).thenReturn(false);
        when(eventProviderPort.findDrivers("session-1"))
                .thenReturn(List.of(new Driver("driver-99", "Other Driver")));

        assertThatThrownBy(() -> placeBetService.placeBet(validCommand()))
                .isInstanceOf(DriverNotFoundException.class)
                .hasMessageContaining("driver-1");

        verifyNoInteractions(betRepositoryPort, debitUserUseCase);
    }

    @Test
    void placeBetSavesCorrectBetData() {
        stubSaveWithId(42L);
        when(outcomeService.isSessionClosed("session-1")).thenReturn(false);
        when(eventProviderPort.findDrivers("session-1"))
                .thenReturn(List.of(new Driver("driver-1", "Max Verstappen")));
        when(oddsCalculationPort.generateOdds("driver-1", "session-1")).thenReturn(8);

        placeBetService.placeBet(validCommand());

        ArgumentCaptor<Bet> betCaptor = ArgumentCaptor.forClass(Bet.class);
        verify(betRepositoryPort).save(betCaptor.capture());
        Bet savedBet = betCaptor.getValue();
        assertThat(savedBet.getUserId()).isEqualTo(1L);
        assertThat(savedBet.getOdds()).isEqualTo(8);
    }
}
