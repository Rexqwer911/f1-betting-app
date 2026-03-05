package com.f1betting.shared;

import com.f1betting.shared.validation.MaxCurrentYearValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.assertj.core.api.Assertions.assertThat;

class MaxCurrentYearValidatorTest {

    private MaxCurrentYearValidator validator;

    @BeforeEach
    void setUp() {
        validator = new MaxCurrentYearValidator();
    }

    @Test
    void nullValueIsValid() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void currentYearIsValid() {
        int currentYear = Year.now().getValue();
        assertThat(validator.isValid(currentYear, null)).isTrue();
    }

    @Test
    void pastYearIsValid() {
        assertThat(validator.isValid(1950, null)).isTrue();
    }

    @Test
    void futureYearIsInvalid() {
        int futureYear = Year.now().getValue() + 1;
        assertThat(validator.isValid(futureYear, null)).isFalse();
    }
}


