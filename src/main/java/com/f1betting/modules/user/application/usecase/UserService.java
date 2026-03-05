package com.f1betting.modules.user.application.usecase;

import com.f1betting.modules.user.application.command.RegisterUserCommand;
import com.f1betting.modules.user.application.dto.UserDTO;
import com.f1betting.modules.user.application.dto.UserBalanceDTO;

public interface UserService {

    UserDTO register(RegisterUserCommand command);

    UserBalanceDTO getBalance(Long userId);
}

