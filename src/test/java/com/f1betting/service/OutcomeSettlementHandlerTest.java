package com.f1betting.service;

import com.f1betting.modules.betting.application.usecase.BetSettlementUseCase;
import com.f1betting.modules.betting.application.handlers.OutcomeSettlementHandler;
import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.shared.events.OutcomeRegisteredEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutcomeSettlementHandlerTest {

    @Mock
    private BetRepositoryPort betRepositoryPort;
    @Mock
    private BetSettlementUseCase betSettlementUseCase;

    @InjectMocks
    private OutcomeSettlementHandler handler;

    @Test
    void onOutcomeRegisteredSettlesAllPendingBets() {
        Bet bet1 = new Bet(1L, "session-1", "driver-1", 5, new BigDecimal("10.00"), LocalDateTime.now());
        Bet bet2 = new Bet(2L, "session-1", "driver-2", 3, new BigDecimal("20.00"), LocalDateTime.now());
        when(betRepositoryPort.findPendingBySession("session-1")).thenReturn(List.of(bet1, bet2));

        handler.onOutcomeRegistered(new OutcomeRegisteredEvent("session-1", "driver-1"));

        verify(betSettlementUseCase, times(2)).settleBet(any(), eq("driver-1"));
    }

    @Test
    void onOutcomeRegisteredHandlesNoPendingBets() {
        when(betRepositoryPort.findPendingBySession("session-1")).thenReturn(List.of());

        handler.onOutcomeRegistered(new OutcomeRegisteredEvent("session-1", "driver-1"));

        verifyNoInteractions(betSettlementUseCase);
    }

    @Test
    void onOutcomeRegisteredContinuesOnBetSettlementFailure() {
        Bet bet1 = new Bet(1L, "session-1", "driver-1", 5, new BigDecimal("10.00"), LocalDateTime.now());
        Bet bet2 = new Bet(2L, "session-1", "driver-1", 5, new BigDecimal("10.00"), LocalDateTime.now());
        when(betRepositoryPort.findPendingBySession("session-1")).thenReturn(List.of(bet1, bet2));
        doThrow(new RuntimeException("DB error"))
                .doNothing()
                .when(betSettlementUseCase).settleBet(any(), anyString());

        // Should NOT throw — errors are swallowed per handler logic
        handler.onOutcomeRegistered(new OutcomeRegisteredEvent("session-1", "driver-1"));

        verify(betSettlementUseCase, times(2)).settleBet(any(), anyString());
    }
}

