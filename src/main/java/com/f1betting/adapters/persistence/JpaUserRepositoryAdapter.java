package com.f1betting.adapters.persistence;

import com.f1betting.modules.user.domain.User;
import com.f1betting.modules.user.domain.UserTransaction;
import com.f1betting.modules.user.ports.outgoing.UserRepositoryPort;
import com.f1betting.shared.exceptions.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JpaUserRepositoryAdapter implements UserRepositoryPort {

    private final JpaUserRepository jpaUserRepository;
    private final JpaUserTransactionRepository jpaUserTransactionRepository;

    @Override
    public User findById(Long userId) {
        return jpaUserRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }

    @Override
    public User findByIdForUpdate(Long userId) {
        return jpaUserRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }

    @Override
    public void save(User user) {
        jpaUserRepository.save(user);
    }

    @Override
    public void saveTransaction(UserTransaction transaction) {
        jpaUserTransactionRepository.save(transaction);
    }
}
