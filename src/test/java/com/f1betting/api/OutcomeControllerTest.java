package com.f1betting.api;

import com.f1betting.modules.outcome.application.command.OutcomeCommand;
import com.f1betting.modules.outcome.application.dto.OutcomeDTO;
import com.f1betting.modules.outcome.application.usecase.OutcomeService;
import com.f1betting.shared.exceptions.DriverNotFoundException;
import com.f1betting.shared.exceptions.OutcomeAlreadyExistsException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OutcomeController.class)
class OutcomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OutcomeService outcomeService;

    private OutcomeCommand validCommand() {
        return new OutcomeCommand("session-1", "driver-1");
    }

    @Test
    void registerOutcomeReturns201WithOutcomeDTO() throws Exception {
        OutcomeDTO dto = new OutcomeDTO("session-1", "driver-1", LocalDateTime.now());
        when(outcomeService.registerOutcome(any(OutcomeCommand.class))).thenReturn(dto);

        mockMvc.perform(post("/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").value("session-1"))
                .andExpect(jsonPath("$.winnerDriverId").value("driver-1"))
                .andExpect(jsonPath("$.processedAt").isNotEmpty());
    }

    @Test
    void registerOutcomeReturns400WhenBodyInvalid() throws Exception {
        mockMvc.perform(post("/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registerOutcomeReturns400WhenDriverNotInSession() throws Exception {
        when(outcomeService.registerOutcome(any()))
                .thenThrow(new DriverNotFoundException("Driver not found"));

        mockMvc.perform(post("/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registerOutcomeReturns409WhenAlreadyExists() throws Exception {
        when(outcomeService.registerOutcome(any()))
                .thenThrow(new OutcomeAlreadyExistsException("Outcome already registered"));

        mockMvc.perform(post("/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Outcome already registered"));
    }

    @Test
    void registerOutcomeReturns400WhenSessionIdIsBlank() throws Exception {
        OutcomeCommand bad = new OutcomeCommand("", "driver-1");

        mockMvc.perform(post("/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}

