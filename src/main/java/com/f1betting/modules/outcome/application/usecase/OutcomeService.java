package com.f1betting.modules.outcome.application.usecase;

import com.f1betting.modules.outcome.application.command.OutcomeCommand;
import com.f1betting.modules.outcome.application.dto.OutcomeDTO;

public interface OutcomeService {

    OutcomeDTO registerOutcome(OutcomeCommand command);

    boolean isSessionClosed(String sessionId);
}

