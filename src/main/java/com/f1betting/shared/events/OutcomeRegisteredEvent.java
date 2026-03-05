package com.f1betting.shared.events;


public record OutcomeRegisteredEvent(String sessionId, String winnerDriverId) {
}
