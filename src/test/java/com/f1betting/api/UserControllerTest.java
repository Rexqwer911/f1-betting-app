package com.f1betting.api;

import com.f1betting.modules.user.application.dto.UserBalanceDTO;
import com.f1betting.modules.user.application.dto.UserDTO;
import com.f1betting.modules.user.application.usecase.UserService;
import com.f1betting.shared.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void registerReturns201WithUserDTO() throws Exception {
        UserDTO dto = new UserDTO(1L, new BigDecimal("100.00"), LocalDateTime.now());
        when(userService.register(any())).thenReturn(dto);

        mockMvc.perform(post("/users"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void getBalanceReturns200WithBalance() throws Exception {
        UserBalanceDTO dto = new UserBalanceDTO(1L, new BigDecimal("75.50"));
        when(userService.getBalance(1L)).thenReturn(dto);

        mockMvc.perform(get("/users/1/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.balance").value(75.50));
    }

    @Test
    void getBalanceReturns404WhenUserNotFound() throws Exception {
        when(userService.getBalance(999L)).thenThrow(new UserNotFoundException("User 999 not found"));

        mockMvc.perform(get("/users/999/balance"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User 999 not found"));
    }
}

