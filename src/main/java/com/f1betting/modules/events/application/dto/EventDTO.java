package com.f1betting.modules.events.application.dto;

import java.util.List;

public record EventDTO(
        String sessionId,
        int year,
        String country,
        String sessionType,
        List<DriverOddsDTO> drivers
) {
}

