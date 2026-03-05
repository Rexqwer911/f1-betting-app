package com.f1betting.modules.outcome.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "outcomes")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Outcome {

    @Id
    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "winner_driver_id", nullable = false)
    private String winnerDriverId;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    public Outcome(String sessionId, String winnerDriverId, LocalDateTime processedAt) {
        this.sessionId = sessionId;
        this.winnerDriverId = winnerDriverId;
        this.processedAt = processedAt;
    }
}
