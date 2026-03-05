package com.f1betting.modules.user.application.usecase;

import com.f1betting.modules.user.application.command.CreditUserCommand;

public interface CreditUserUseCase {

    void creditUser(CreditUserCommand command);
}

