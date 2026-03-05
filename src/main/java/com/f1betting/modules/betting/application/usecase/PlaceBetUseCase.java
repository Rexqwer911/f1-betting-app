package com.f1betting.modules.betting.application.usecase;

import com.f1betting.modules.betting.application.command.PlaceBetCommand;
import com.f1betting.modules.betting.application.dto.BetDTO;

public interface PlaceBetUseCase {

    BetDTO placeBet(PlaceBetCommand command);
}

