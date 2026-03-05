package com.f1betting.modules.betting.application.usecase;

public interface BetSettlementUseCase {

    void settleBet(Long betId, String winnerDriverId);
}

