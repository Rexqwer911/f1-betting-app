package com.f1betting.shared;

import com.f1betting.shared.money.MoneyUtils;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyUtilsTest {

    @Test
    void roundRoundsHalfUp() {
        BigDecimal value = new BigDecimal("10.555");
        assertThat(MoneyUtils.round(value)).isEqualByComparingTo(new BigDecimal("10.56"));
    }

    @Test
    void roundDoesNotChangeAlreadyRoundedValue() {
        BigDecimal value = new BigDecimal("10.50");
        assertThat(MoneyUtils.round(value)).isEqualByComparingTo(new BigDecimal("10.50"));
    }

    @Test
    void roundTruncatesWhenLessThanHalf() {
        BigDecimal value = new BigDecimal("10.554");
        assertThat(MoneyUtils.round(value)).isEqualByComparingTo(new BigDecimal("10.55"));
    }

    @Test
    void roundWorksWithWholeNumbers() {
        BigDecimal value = new BigDecimal("100");
        assertThat(MoneyUtils.round(value)).isEqualByComparingTo(new BigDecimal("100.00"));
    }
}

