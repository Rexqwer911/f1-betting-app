package com.f1betting.modules.events.ports.outgoing;

import com.f1betting.modules.events.domain.Driver;
import com.f1betting.modules.events.domain.Session;
import com.f1betting.shared.dto.FilterDTO;

import java.util.List;

public interface EventProviderPort {

    List<Session> findSessions(FilterDTO filter);

    List<Driver> findDrivers(String sessionId);
}

