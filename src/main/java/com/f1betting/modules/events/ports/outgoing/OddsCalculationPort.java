package com.f1betting.modules.events.ports.outgoing;

public interface OddsCalculationPort {

    int generateOdds(String driverId, String sessionId);
}

