package com.f1betting.adapters.persistence;

import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.shared.enums.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface JpaBetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findBySessionIdAndStatus(String sessionId, BetStatus status);
}

