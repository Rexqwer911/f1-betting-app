package com.f1betting.adapters.persistence;

import com.f1betting.modules.outcome.domain.Outcome;
import com.f1betting.modules.outcome.ports.outgoing.OutcomeRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JpaOutcomeRepositoryAdapter implements OutcomeRepositoryPort {

    private final JpaOutcomeRepository jpaOutcomeRepository;

    @Override
    public void save(Outcome outcome) {
        jpaOutcomeRepository.save(outcome);
    }

    @Override
    public boolean existsBySessionId(String sessionId) {
        return jpaOutcomeRepository.existsById(sessionId);
    }
}
