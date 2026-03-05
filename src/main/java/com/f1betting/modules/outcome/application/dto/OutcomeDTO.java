package com.f1betting.modules.outcome.application.dto;

import java.time.LocalDateTime;

public record OutcomeDTO(String sessionId, String winnerDriverId, LocalDateTime processedAt) {
}

