package com.f1betting.api;

import com.f1betting.modules.events.application.dto.DriverOddsDTO;
import com.f1betting.modules.events.application.dto.EventDTO;
import com.f1betting.modules.events.application.usecase.ListEventsUseCase;
import com.f1betting.shared.dto.FilterDTO;
import com.f1betting.shared.exceptions.ExternalProviderException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListEventsUseCase listEventsUseCase;

    @Test
    void getEventsReturns200WithEventList() throws Exception {
        EventDTO event = new EventDTO(
                "s-1", 2024, "Italy", "Race",
                List.of(new DriverOddsDTO("d-1", "Max Verstappen", 5))
        );
        when(listEventsUseCase.getEvents(any(FilterDTO.class))).thenReturn(List.of(event));

        mockMvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sessionId").value("s-1"))
                .andExpect(jsonPath("$[0].country").value("Italy"))
                .andExpect(jsonPath("$[0].drivers[0].driverId").value("d-1"))
                .andExpect(jsonPath("$[0].drivers[0].odds").value(5));
    }

    @Test
    void getEventsWithFilterParamsReturns200() throws Exception {
        when(listEventsUseCase.getEvents(any(FilterDTO.class))).thenReturn(List.of());

        mockMvc.perform(get("/events")
                        .param("year", "2024")
                        .param("country", "Italy")
                        .param("sessionType", "Race"))
                .andExpect(status().isOk());
    }

    @Test
    void getEventsReturns400WhenYearBelowMinimum() throws Exception {
        mockMvc.perform(get("/events").param("year", "1949"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getEventsReturns400WhenYearInFuture() throws Exception {
        mockMvc.perform(get("/events").param("year", "2099"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getEventsReturns502WhenExternalProviderFails() throws Exception {
        when(listEventsUseCase.getEvents(any(FilterDTO.class)))
                .thenThrow(new ExternalProviderException("F1 API unavailable"));

        mockMvc.perform(get("/events"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.message").value("F1 API unavailable"));
    }
}

