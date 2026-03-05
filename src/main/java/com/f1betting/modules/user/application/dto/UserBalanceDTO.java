package com.f1betting.modules.user.application.dto;

import java.math.BigDecimal;

public record UserBalanceDTO(Long userId, BigDecimal balance) {
}

