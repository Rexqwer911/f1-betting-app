package com.f1betting.service;

import com.f1betting.modules.betting.application.service.BetSettlementService;
import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.modules.user.application.command.CreditUserCommand;
import com.f1betting.modules.user.application.usecase.CreditUserUseCase;
import com.f1betting.shared.enums.BetStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetSettlementServiceTest {

    @Mock
    private BetRepositoryPort betRepositoryPort;
    @Mock
    private CreditUserUseCase creditUserUseCase;

    @InjectMocks
    private BetSettlementService betSettlementService;

    private Bet pendingBet(Long id, String driverId, BigDecimal amount, int odds) {
        Bet bet = new Bet(1L, "session-1", driverId, odds, amount, LocalDateTime.now());
        ReflectionTestUtils.setField(bet, "id", id);
        return bet;
    }

    @Test
    void settleBetCreditsUserWhenDriverWins() {
        Bet bet = pendingBet(1L, "driver-1", new BigDecimal("10.00"), 5);
        when(betRepositoryPort.findById(1L)).thenReturn(bet);

        betSettlementService.settleBet(1L, "driver-1");

        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
        ArgumentCaptor<CreditUserCommand> captor = ArgumentCaptor.forClass(CreditUserCommand.class);
        verify(creditUserUseCase).creditUser(captor.capture());
        assertThat(captor.getValue().amount()).isEqualByComparingTo(new BigDecimal("50.00"));
        verify(betRepositoryPort).save(bet);
    }

    @Test
    void settleBetDoesNotCreditWhenDriverLoses() {
        Bet bet = pendingBet(2L, "driver-2", new BigDecimal("10.00"), 5);
        when(betRepositoryPort.findById(2L)).thenReturn(bet);

        betSettlementService.settleBet(2L, "driver-1");

        assertThat(bet.getStatus()).isEqualTo(BetStatus.LOST);
        verifyNoInteractions(creditUserUseCase);
        verify(betRepositoryPort).save(bet);
    }

    @Test
    void settleBetRoundsPrizeToTwoDecimalPlaces() {
        Bet bet = pendingBet(3L, "driver-1", new BigDecimal("10.555"), 3);
        when(betRepositoryPort.findById(3L)).thenReturn(bet);

        betSettlementService.settleBet(3L, "driver-1");

        ArgumentCaptor<CreditUserCommand> captor = ArgumentCaptor.forClass(CreditUserCommand.class);
        verify(creditUserUseCase).creditUser(captor.capture());
        // 10.555 * 3 = 31.665 → rounded HALF_UP = 31.67
        assertThat(captor.getValue().amount()).isEqualByComparingTo(new BigDecimal("31.67"));
    }
}

