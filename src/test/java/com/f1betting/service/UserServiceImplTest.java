package com.f1betting.service;

import com.f1betting.modules.user.application.command.CreditUserCommand;
import com.f1betting.modules.user.application.command.DebitUserCommand;
import com.f1betting.modules.user.application.command.RegisterUserCommand;
import com.f1betting.modules.user.application.dto.UserBalanceDTO;
import com.f1betting.modules.user.application.dto.UserDTO;
import com.f1betting.modules.user.application.service.UserServiceImpl;
import com.f1betting.modules.user.domain.TransactionType;
import com.f1betting.modules.user.domain.User;
import com.f1betting.modules.user.domain.UserTransaction;
import com.f1betting.modules.user.ports.outgoing.UserRepositoryPort;
import com.f1betting.shared.exceptions.InsufficientBalanceException;
import com.f1betting.shared.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private UserServiceImpl userService;

    private User userWithBalance(String balance) {
        return new User(new BigDecimal(balance), LocalDateTime.now());
    }

    // ── register ──────────────────────────────────────────────────────────────

    @Test
    void registerCreatesUserWithInitialBalance() {
        userService.register(new RegisterUserCommand());

        verify(userRepositoryPort).save(any(User.class));
        ArgumentCaptor<UserTransaction> txCaptor = ArgumentCaptor.forClass(UserTransaction.class);
        verify(userRepositoryPort).saveTransaction(txCaptor.capture());
        assertThat(txCaptor.getValue().getType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(txCaptor.getValue().getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void registerReturnsUserDTOWithHundredBalance() {
        UserDTO result = userService.register(new RegisterUserCommand());
        assertThat(result.balance()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    // ── getBalance ────────────────────────────────────────────────────────────

    @Test
    void getBalanceReturnsUserBalance() {
        User user = userWithBalance("75.50");
        when(userRepositoryPort.findById(1L)).thenReturn(user);

        UserBalanceDTO result = userService.getBalance(1L);

        assertThat(result.balance()).isEqualByComparingTo(new BigDecimal("75.50"));
    }

    @Test
    void getBalanceThrowsWhenUserNotFound() {
        when(userRepositoryPort.findById(999L)).thenThrow(new UserNotFoundException("User not found"));

        assertThatThrownBy(() -> userService.getBalance(999L))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ── debitUser ─────────────────────────────────────────────────────────────

    @Test
    void debitUserReducesBalanceAndSavesTransaction() {
        User user = userWithBalance("100.00");
        when(userRepositoryPort.findByIdForUpdate(1L)).thenReturn(user);

        userService.debitUser(new DebitUserCommand(1L, new BigDecimal("30.00"), "bet-1"));

        assertThat(user.getBalance()).isEqualByComparingTo(new BigDecimal("70.00"));
        verify(userRepositoryPort).save(user);
        ArgumentCaptor<UserTransaction> txCaptor = ArgumentCaptor.forClass(UserTransaction.class);
        verify(userRepositoryPort).saveTransaction(txCaptor.capture());
        assertThat(txCaptor.getValue().getType()).isEqualTo(TransactionType.BET_DEBIT);
        assertThat(txCaptor.getValue().getReferenceId()).isEqualTo("bet-1");
    }

    @Test
    void debitUserThrowsWhenInsufficientBalance() {
        User user = userWithBalance("5.00");
        when(userRepositoryPort.findByIdForUpdate(1L)).thenReturn(user);

        assertThatThrownBy(() -> userService.debitUser(new DebitUserCommand(1L, new BigDecimal("10.00"), "bet-1")))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    // ── creditUser ────────────────────────────────────────────────────────────

    @Test
    void creditUserIncreasesBalanceAndSavesTransaction() {
        User user = userWithBalance("50.00");
        when(userRepositoryPort.findById(1L)).thenReturn(user);

        userService.creditUser(new CreditUserCommand(1L, new BigDecimal("25.00"), "bet-1"));

        assertThat(user.getBalance()).isEqualByComparingTo(new BigDecimal("75.00"));
        verify(userRepositoryPort).save(user);
        ArgumentCaptor<UserTransaction> txCaptor = ArgumentCaptor.forClass(UserTransaction.class);
        verify(userRepositoryPort).saveTransaction(txCaptor.capture());
        assertThat(txCaptor.getValue().getType()).isEqualTo(TransactionType.BET_CREDIT);
        assertThat(txCaptor.getValue().getReferenceId()).isEqualTo("bet-1");
    }
}

