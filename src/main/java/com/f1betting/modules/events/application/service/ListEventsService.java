package com.f1betting.modules.events.application.service;

import com.f1betting.modules.events.application.dto.DriverOddsDTO;
import com.f1betting.modules.events.application.dto.EventDTO;
import com.f1betting.modules.events.application.usecase.ListEventsUseCase;
import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.domain.Session;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.modules.events.ports.outgoing.OddsCalculationPort;
import com.f1betting.shared.dto.FilterDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListEventsService implements ListEventsUseCase {

    private final EventProviderPort eventProviderPort;
    private final OddsCalculationPort oddsCalculationPort;

    @Override
    public List<EventDTO> getEvents(FilterDTO filter) {
        List<Session> sessions = eventProviderPort.findSessions(filter);

        return sessions.stream()
                .map(session -> {
                    List<Driver> drivers = eventProviderPort.findDrivers(session.getSessionId());
                    List<DriverOddsDTO> driverOdds = drivers.stream()
                            .map(driver -> new DriverOddsDTO(
                                    driver.getDriverId(),
                                    driver.getFullName(),
                                    oddsCalculationPort.generateOdds(driver.getDriverId(), session.getSessionId())
                            ))
                            .toList();

                    return new EventDTO(
                            session.getSessionId(),
                            session.getYear(),
                            session.getCountry(),
                            session.getSessionType(),
                            driverOdds
                    );
                })
                .toList();
    }
}
