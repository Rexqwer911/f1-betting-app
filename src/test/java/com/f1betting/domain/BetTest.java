package com.f1betting.domain;

import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.shared.enums.BetStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BetTest {

    private Bet createBet(BigDecimal amount, int odds) {
        return new Bet(1L, "session-1", "driver-1", odds, amount, LocalDateTime.now());
    }

    @Test
    void newBetStatusIsPending() {
        Bet bet = createBet(new BigDecimal("10.00"), 5);
        assertThat(bet.getStatus()).isEqualTo(BetStatus.PENDING);
    }

    @Test
    void winChangesStatusToWon() {
        Bet bet = createBet(new BigDecimal("10.00"), 5);
        bet.win();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
    }

    @Test
    void loseChangesStatusToLost() {
        Bet bet = createBet(new BigDecimal("10.00"), 5);
        bet.lose();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.LOST);
    }

    @Test
    void calculatePrizeReturnsAmountMultipliedByOdds() {
        Bet bet = createBet(new BigDecimal("10.00"), 5);
        BigDecimal prize = bet.calculatePrize();
        assertThat(prize).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    void calculatePrizeWithDecimalAmount() {
        Bet bet = createBet(new BigDecimal("12.50"), 3);
        BigDecimal prize = bet.calculatePrize();
        assertThat(prize).isEqualByComparingTo(new BigDecimal("37.50"));
    }

    @Test
    void betStoresAllFields() {
        LocalDateTime now = LocalDateTime.now();
        Bet bet = new Bet(42L, "s-99", "d-33", 7, new BigDecimal("25.00"), now);

        assertThat(bet.getUserId()).isEqualTo(42L);
        assertThat(bet.getSessionId()).isEqualTo("s-99");
        assertThat(bet.getDriverId()).isEqualTo("d-33");
        assertThat(bet.getOdds()).isEqualTo(7);
        assertThat(bet.getAmount()).isEqualByComparingTo(new BigDecimal("25.00"));
        assertThat(bet.getCreatedAt()).isEqualTo(now);
    }
}

