package com.f1betting.modules.betting.application.command;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PlaceBetCommand(
        @NotNull Long userId,
        @NotNull @NotBlank String sessionId,
        @NotNull @NotBlank String driverId,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount
) {
}

