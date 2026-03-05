package com.f1betting.modules.betting.application.service;

import com.f1betting.modules.betting.application.usecase.BetSettlementUseCase;
import com.f1betting.modules.betting.domain.Bet;
import com.f1betting.modules.betting.ports.outgoing.BetRepositoryPort;
import com.f1betting.modules.user.application.command.CreditUserCommand;
import com.f1betting.modules.user.application.usecase.CreditUserUseCase;
import com.f1betting.shared.money.MoneyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BetSettlementService implements BetSettlementUseCase {

    private final BetRepositoryPort betRepositoryPort;
    private final CreditUserUseCase creditUserUseCase;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void settleBet(Long betId, String winnerDriverId) {
        Bet bet = betRepositoryPort.findById(betId);

        BigDecimal prize;

        if (bet.getDriverId().equals(winnerDriverId)) {
            bet.win();
            prize = MoneyUtils.round(bet.calculatePrize());
            creditUserUseCase.creditUser(new CreditUserCommand(
                    bet.getUserId(),
                    prize,
                    bet.getId().toString()
            ));
        } else {
            bet.lose();
        }

        betRepositoryPort.save(bet);
    }
}
