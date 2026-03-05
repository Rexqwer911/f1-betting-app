package com.f1betting.api;

import com.f1betting.modules.betting.application.command.PlaceBetCommand;
import com.f1betting.modules.betting.application.dto.BetDTO;
import com.f1betting.modules.betting.application.usecase.PlaceBetUseCase;
import com.f1betting.shared.enums.BetStatus;
import com.f1betting.shared.exceptions.DriverNotFoundException;
import com.f1betting.shared.exceptions.InsufficientBalanceException;
import com.f1betting.shared.exceptions.SessionAlreadyClosedException;
import com.f1betting.shared.exceptions.UserNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BetController.class)
class BetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PlaceBetUseCase placeBetUseCase;

    private PlaceBetCommand validCommand() {
        return new PlaceBetCommand(1L, "session-1", "driver-1", new BigDecimal("10.00"));
    }

    @Test
    void placeBetReturns201WithBetDTO() throws Exception {
        BetDTO dto = new BetDTO(1L, 1L, "session-1", "driver-1",
                new BigDecimal("10.00"), 5, BetStatus.PENDING);
        when(placeBetUseCase.placeBet(any(PlaceBetCommand.class))).thenReturn(dto);

        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.betId").value(1))
                .andExpect(jsonPath("$.sessionId").value("session-1"))
                .andExpect(jsonPath("$.driverId").value("driver-1"))
                .andExpect(jsonPath("$.odds").value(5))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void placeBetReturns400WhenBodyIsInvalid() throws Exception {
        // missing required fields
        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void placeBetReturns400WhenAmountIsNegative() throws Exception {
        PlaceBetCommand bad = new PlaceBetCommand(1L, "session-1", "driver-1", new BigDecimal("-5.00"));

        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void placeBetReturns400WhenDriverNotInSession() throws Exception {
        when(placeBetUseCase.placeBet(any()))
                .thenThrow(new DriverNotFoundException("Driver not found in session"));

        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void placeBetReturns404WhenUserNotFound() throws Exception {
        when(placeBetUseCase.placeBet(any()))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void placeBetReturns409WhenSessionAlreadyClosed() throws Exception {
        when(placeBetUseCase.placeBet(any()))
                .thenThrow(new SessionAlreadyClosedException("Session already closed"));

        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void placeBetReturns422WhenInsufficientBalance() throws Exception {
        when(placeBetUseCase.placeBet(any()))
                .thenThrow(new InsufficientBalanceException("Insufficient balance"));

        mockMvc.perform(post("/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCommand())))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }
}

