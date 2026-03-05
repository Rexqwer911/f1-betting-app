package com.f1betting.modules.betting.domain;

import com.f1betting.shared.enums.BetStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bets")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "driver_id", nullable = false)
    private String driverId;

    @Column(nullable = false)
    private int odds;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Bet(Long userId, String sessionId, String driverId, int odds,
               BigDecimal amount, LocalDateTime createdAt) {
        this.userId = userId;
        this.sessionId = sessionId;
        this.driverId = driverId;
        this.odds = odds;
        this.amount = amount;
        this.status = BetStatus.PENDING;
        this.createdAt = createdAt;
    }

    public void win() {
        this.status = BetStatus.WON;
    }

    public void lose() {
        this.status = BetStatus.LOST;
    }

    public BigDecimal calculatePrize() {
        return amount.multiply(BigDecimal.valueOf(odds));
    }
}
