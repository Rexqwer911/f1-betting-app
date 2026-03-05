package com.f1betting.modules.user.application.command;

import java.math.BigDecimal;

public record DebitUserCommand(Long userId, BigDecimal amount, String referenceId) {
}

