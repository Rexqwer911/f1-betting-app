package com.f1betting.modules.betting.ports.outgoing;

import com.f1betting.modules.betting.domain.Bet;

import java.util.List;

public interface BetRepositoryPort {

    Bet findById(Long id);

    void save(Bet bet);

    List<Bet> findPendingBySession(String sessionId);
}

