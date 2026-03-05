package com.f1betting.domain;

import com.f1betting.modules.user.domain.User;
import com.f1betting.shared.exceptions.InsufficientBalanceException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    private User createUser(String balance) {
        return new User(new BigDecimal(balance), LocalDateTime.now());
    }

    @Test
    void debitReducesBalance() {
        User user = createUser("100.00");
        user.debit(new BigDecimal("30.00"));
        assertThat(user.getBalance()).isEqualByComparingTo(new BigDecimal("70.00"));
    }

    @Test
    void debitExactBalanceLeavesZero() {
        User user = createUser("50.00");
        user.debit(new BigDecimal("50.00"));
        assertThat(user.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void debitMoreThanBalanceThrowsInsufficientBalanceException() {
        User user = createUser("20.00");
        assertThatThrownBy(() -> user.debit(new BigDecimal("20.01")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("balance");
    }

    @Test
    void creditIncreasesBalance() {
        User user = createUser("100.00");
        user.credit(new BigDecimal("50.00"));
        assertThat(user.getBalance()).isEqualByComparingTo(new BigDecimal("150.00"));
    }

    @Test
    void creditZeroDoesNotChangeBalance() {
        User user = createUser("100.00");
        user.credit(BigDecimal.ZERO);
        assertThat(user.getBalance()).isEqualByComparingTo(new BigDecimal("100.00"));
    }
}

