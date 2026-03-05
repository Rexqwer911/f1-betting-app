package com.f1betting.modules.outcome.application.service;

import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.modules.outcome.application.command.OutcomeCommand;
import com.f1betting.modules.outcome.application.dto.OutcomeDTO;
import com.f1betting.modules.outcome.application.usecase.OutcomeService;
import com.f1betting.modules.outcome.domain.Outcome;
import com.f1betting.modules.outcome.ports.outgoing.OutcomeRepositoryPort;
import com.f1betting.shared.events.OutcomeRegisteredEvent;
import com.f1betting.shared.exceptions.DriverNotFoundException;
import com.f1betting.shared.exceptions.OutcomeAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutcomeServiceImpl implements OutcomeService {

    private final OutcomeRepositoryPort outcomeRepositoryPort;
    private final EventProviderPort eventProviderPort;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public OutcomeDTO registerOutcome(OutcomeCommand command) {
        if (outcomeRepositoryPort.existsBySessionId(command.sessionId())) {
            throw new OutcomeAlreadyExistsException(
                    "Outcome for session " + command.sessionId() + " already registered");
        }

        List<Driver> drivers = eventProviderPort.findDrivers(command.sessionId());
        boolean driverExists = drivers.stream()
                .anyMatch(d -> d.getDriverId().equals(command.winnerDriverId()));
        if (!driverExists) {
            throw new DriverNotFoundException(
                    "Driver " + command.winnerDriverId() + " not found in session " + command.sessionId());
        }

        LocalDateTime now = LocalDateTime.now();
        Outcome outcome = new Outcome(command.sessionId(), command.winnerDriverId(), now);
        outcomeRepositoryPort.save(outcome);

        eventPublisher.publishEvent(new OutcomeRegisteredEvent(command.sessionId(), command.winnerDriverId()));

        return new OutcomeDTO(outcome.getSessionId(), outcome.getWinnerDriverId(), outcome.getProcessedAt());
    }

    @Override
    public boolean isSessionClosed(String sessionId) {
        return outcomeRepositoryPort.existsBySessionId(sessionId);
    }
}
