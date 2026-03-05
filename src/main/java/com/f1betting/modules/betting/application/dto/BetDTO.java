package com.f1betting.modules.betting.application.dto;

import com.f1betting.shared.enums.BetStatus;

import java.math.BigDecimal;

public record BetDTO(
        Long betId,
        Long userId,
        String sessionId,
        String driverId,
        BigDecimal amount,
        int odds,
        BetStatus status
) {
}

