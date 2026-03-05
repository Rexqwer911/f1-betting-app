package com.f1betting.adapters.odds;

import com.f1betting.modules.events.ports.outgoing.OddsCalculationPort;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class RandomOddsAdapter implements OddsCalculationPort {

    @Getter
    @AllArgsConstructor
    private enum OddsValue {

        TWO(2), THREE(3), FOUR(4);

        private final int value;
    }

    private static final OddsValue[] VALUES = OddsValue.values();
    private final Random random = new Random();

    @Override
    public int generateOdds(String driverId, String sessionId) {
        return VALUES[random.nextInt(VALUES.length)].getValue();
    }
}

