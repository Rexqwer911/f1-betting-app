package com.f1betting.adapters.persistence;

import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.shared.enums.BetStatus;
import com.f1betting.shared.exceptions.BetNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaBetRepositoryAdapter implements BetRepositoryPort {

    private final JpaBetRepository jpaBetRepository;

    @Override
    public Bet findById(Long id) {
        return jpaBetRepository.findById(id)
                .orElseThrow(() -> new BetNotFoundException("Bet not found: " + id));
    }

    @Override
    public void save(Bet bet) {
        jpaBetRepository.save(bet);
    }

    @Override
    public List<Bet> findPendingBySession(String sessionId) {
        return jpaBetRepository.findBySessionIdAndStatus(sessionId, BetStatus.PENDING);
    }
}
