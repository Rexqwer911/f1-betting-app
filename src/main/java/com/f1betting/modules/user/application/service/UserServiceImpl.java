package com.f1betting.modules.user.application.service;

import com.f1betting.modules.user.application.command.CreditUserCommand;
import com.f1betting.modules.user.application.command.DebitUserCommand;
import com.f1betting.modules.user.application.command.RegisterUserCommand;
import com.f1betting.modules.user.application.dto.UserBalanceDTO;
import com.f1betting.modules.user.application.dto.UserDTO;
import com.f1betting.modules.user.application.usecase.CreditUserUseCase;
import com.f1betting.modules.user.application.usecase.DebitUserUseCase;
import com.f1betting.modules.user.application.usecase.UserService;
import com.f1betting.modules.user.domain.TransactionType;
import com.f1betting.modules.user.domain.User;
import com.f1betting.modules.user.domain.UserTransaction;
import com.f1betting.modules.user.ports.outgoing.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, CreditUserUseCase, DebitUserUseCase {

    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("100.00");

    private final UserRepositoryPort userRepositoryPort;

    @Override
    @Transactional
    public UserDTO register(RegisterUserCommand command) {
        LocalDateTime now = LocalDateTime.now();
        User user = new User(INITIAL_BALANCE, now);
        userRepositoryPort.save(user);

        UserTransaction depositTransaction = new UserTransaction(
                user.getId(),
                TransactionType.DEPOSIT,
                INITIAL_BALANCE,
                INITIAL_BALANCE,
                null,
                now
        );
        userRepositoryPort.saveTransaction(depositTransaction);

        return toUserDTO(user);
    }

    @Override
    @Transactional
    public UserBalanceDTO getBalance(Long userId) {
        User user = userRepositoryPort.findById(userId);
        return new UserBalanceDTO(user.getId(), user.getBalance());
    }

    @Override
    @Transactional
    public void debitUser(DebitUserCommand command) {
        User user = userRepositoryPort.findByIdForUpdate(command.userId());
        user.debit(command.amount());
        userRepositoryPort.save(user);

        UserTransaction transaction = new UserTransaction(
                user.getId(),
                TransactionType.BET_DEBIT,
                command.amount(),
                user.getBalance(),
                command.referenceId(),
                LocalDateTime.now()
        );
        userRepositoryPort.saveTransaction(transaction);
    }

    @Override
    @Transactional
    public void creditUser(CreditUserCommand command) {
        User user = userRepositoryPort.findById(command.userId());
        user.credit(command.amount());
        userRepositoryPort.save(user);

        UserTransaction transaction = new UserTransaction(
                user.getId(),
                TransactionType.BET_CREDIT,
                command.amount(),
                user.getBalance(),
                command.referenceId(),
                LocalDateTime.now()
        );
        userRepositoryPort.saveTransaction(transaction);
    }

    private UserDTO toUserDTO(User user) {
        return new UserDTO(user.getId(), user.getBalance(), user.getCreatedAt());
    }
}
