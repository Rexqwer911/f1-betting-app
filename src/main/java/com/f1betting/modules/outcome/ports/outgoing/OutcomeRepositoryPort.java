package com.f1betting.modules.outcome.ports.outgoing;

import com.f1betting.modules.outcome.domain.Outcome;

public interface OutcomeRepositoryPort {

    void save(Outcome outcome);

    boolean existsBySessionId(String sessionId);
}

