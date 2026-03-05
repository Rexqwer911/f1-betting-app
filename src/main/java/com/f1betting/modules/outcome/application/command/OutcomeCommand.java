package com.f1betting.modules.outcome.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OutcomeCommand(
        @NotNull @NotBlank String sessionId,
        @NotNull @NotBlank String winnerDriverId
) {
}

