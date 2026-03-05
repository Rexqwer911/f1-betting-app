package com.f1betting.modules.user.application.usecase;

import com.f1betting.modules.user.application.command.DebitUserCommand;

public interface DebitUserUseCase {

    void debitUser(DebitUserCommand command);
}

