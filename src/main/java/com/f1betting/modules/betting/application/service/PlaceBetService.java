package com.f1betting.modules.betting.application.service;

import com.f1betting.modules.betting.application.command.PlaceBetCommand;
import com.f1betting.modules.betting.application.dto.BetDTO;
import com.f1betting.modules.betting.application.usecase.PlaceBetUseCase;
import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.modules.events.ports.outgoing.OddsCalculationPort;
import com.f1betting.modules.outcome.application.usecase.OutcomeService;
import com.f1betting.shared.exceptions.DriverNotFoundException;
import com.f1betting.shared.exceptions.SessionAlreadyClosedException;
import com.f1betting.modules.user.application.command.DebitUserCommand;
import com.f1betting.modules.user.application.usecase.DebitUserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaceBetService implements PlaceBetUseCase {

    private final BetRepositoryPort betRepositoryPort;
    private final EventProviderPort eventProviderPort;
    private final OddsCalculationPort oddsCalculationPort;
    private final OutcomeService outcomeService;
    private final DebitUserUseCase debitUserUseCase;

    @Override
    @Transactional
    public BetDTO placeBet(PlaceBetCommand command) {
        // Level 1 — Check if session is closed
        if (outcomeService.isSessionClosed(command.sessionId())) {
            throw new SessionAlreadyClosedException(
                    "Session " + command.sessionId() + " already has a registered outcome");
        }

        // Level 2 — Validate driver belongs to session
        List<Driver> drivers = eventProviderPort.findDrivers(command.sessionId());
        boolean driverExists = drivers.stream()
                .anyMatch(d -> d.getDriverId().equals(command.driverId()));
        if (!driverExists) {
            throw new DriverNotFoundException(
                    "Driver " + command.driverId() + " not found in session " + command.sessionId());
        }

        // Generate odds
        int odds = oddsCalculationPort.generateOdds(command.driverId(), command.sessionId());

        // Create and save Bet (before debit so bet.id is available as referenceId)
        Bet bet = new Bet(
                command.userId(),
                command.sessionId(),
                command.driverId(),
                odds,
                command.amount(),
                LocalDateTime.now()
        );
        betRepositoryPort.save(bet);

        // Debit user — acquires PESSIMISTIC_WRITE lock inside
        debitUserUseCase.debitUser(new DebitUserCommand(
                command.userId(),
                command.amount(),
                bet.getId().toString()
        ));

        return toDTO(bet);
    }

    private BetDTO toDTO(Bet bet) {
        return new BetDTO(
                bet.getId(),
                bet.getUserId(),
                bet.getSessionId(),
                bet.getDriverId(),
                bet.getAmount(),
                bet.getOdds(),
                bet.getStatus()
        );
    }
}
