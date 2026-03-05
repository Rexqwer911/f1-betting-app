package com.f1betting.modules.user.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserDTO(Long userId, BigDecimal balance, LocalDateTime createdAt) {
}

