package com.f1betting.modules.user.application.command;

import java.math.BigDecimal;

public record CreditUserCommand(Long userId, BigDecimal amount, String referenceId) {
}

