package com.f1betting.service;

import com.f1betting.modules.events.application.dto.EventDTO;
import com.f1betting.modules.events.application.service.ListEventsService;
import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.domain.Session;
import com.f1betting.modules.events.ports.outgoing.EventProviderPort;
import com.f1betting.modules.events.ports.outgoing.OddsCalculationPort;
import com.f1betting.shared.dto.FilterDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListEventsServiceTest {

    @Mock
    private EventProviderPort eventProviderPort;
    @Mock
    private OddsCalculationPort oddsCalculationPort;

    @InjectMocks
    private ListEventsService listEventsService;

    @Test
    void getEventsReturnsMappedEventsWithOdds() {
        FilterDTO filter = new FilterDTO(2024, "Italy", "Race");
        Session session = new Session("s-1", 2024, "Italy", "Race");
        Driver driver = new Driver("d-1", "Max Verstappen");

        when(eventProviderPort.findSessions(filter)).thenReturn(List.of(session));
        when(eventProviderPort.findDrivers("s-1")).thenReturn(List.of(driver));
        when(oddsCalculationPort.generateOdds("d-1", "s-1")).thenReturn(4);

        List<EventDTO> result = listEventsService.getEvents(filter);

        assertThat(result).hasSize(1);
        EventDTO event = result.getFirst();
        assertThat(event.sessionId()).isEqualTo("s-1");
        assertThat(event.year()).isEqualTo(2024);
        assertThat(event.country()).isEqualTo("Italy");
        assertThat(event.sessionType()).isEqualTo("Race");
        assertThat(event.drivers()).hasSize(1);
        assertThat(event.drivers().getFirst().driverId()).isEqualTo("d-1");
        assertThat(event.drivers().getFirst().driverName()).isEqualTo("Max Verstappen");
        assertThat(event.drivers().getFirst().odds()).isEqualTo(4);
    }

    @Test
    void getEventsReturnsEmptyListWhenNoSessions() {
        FilterDTO filter = new FilterDTO(null, null, null);
        when(eventProviderPort.findSessions(filter)).thenReturn(List.of());

        List<EventDTO> result = listEventsService.getEvents(filter);

        assertThat(result).isEmpty();
    }

    @Test
    void getEventsHandlesMultipleSessionsAndDrivers() {
        FilterDTO filter = new FilterDTO(2024, null, null);
        Session s1 = new Session("s-1", 2024, "Italy", "Race");
        Session s2 = new Session("s-2", 2024, "Spain", "Qualifying");
        Driver d1 = new Driver("d-1", "Driver One");
        Driver d2 = new Driver("d-2", "Driver Two");

        when(eventProviderPort.findSessions(filter)).thenReturn(List.of(s1, s2));
        when(eventProviderPort.findDrivers("s-1")).thenReturn(List.of(d1, d2));
        when(eventProviderPort.findDrivers("s-2")).thenReturn(List.of(d1));
        when(oddsCalculationPort.generateOdds(anyString(), anyString())).thenReturn(3);

        List<EventDTO> result = listEventsService.getEvents(filter);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).drivers()).hasSize(2);
        assertThat(result.get(1).drivers()).hasSize(1);
    }
}

