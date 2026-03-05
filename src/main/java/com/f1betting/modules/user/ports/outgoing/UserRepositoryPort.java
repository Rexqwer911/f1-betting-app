package com.f1betting.modules.user.ports.outgoing;

import com.f1betting.modules.user.domain.User;
import com.f1betting.modules.user.domain.UserTransaction;

public interface UserRepositoryPort {

    User findById(Long userId);

    User findByIdForUpdate(Long userId);

    void save(User user);

    void saveTransaction(UserTransaction transaction);
}

