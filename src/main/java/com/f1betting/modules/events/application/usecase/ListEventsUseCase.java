package com.f1betting.modules.events.application.usecase;

import com.f1betting.modules.events.application.dto.EventDTO;
import com.f1betting.shared.dto.FilterDTO;

import java.util.List;

public interface ListEventsUseCase {

    List<EventDTO> getEvents(FilterDTO filter);
}

