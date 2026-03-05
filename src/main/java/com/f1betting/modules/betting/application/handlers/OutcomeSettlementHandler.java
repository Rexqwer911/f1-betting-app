package com.f1betting.modules.betting.application.handlers;

import com.f1betting.modules.betting.application.usecase.BetSettlementUseCase;
import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.shared.events.OutcomeRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutcomeSettlementHandler {

    private final BetRepositoryPort betRepositoryPort;
    private final BetSettlementUseCase betSettlementUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOutcomeRegistered(OutcomeRegisteredEvent event) {
        List<Bet> pendingBets = betRepositoryPort.findPendingBySession(event.sessionId());

        for (Bet bet : pendingBets) {
            try {
                betSettlementUseCase.settleBet(bet.getId(), event.winnerDriverId());
            } catch (Exception e) {
                log.error("Failed to settle bet {} for session {}: {}",
                        bet.getId(), event.sessionId(), e.getMessage(), e);
            }
        }
    }
}
