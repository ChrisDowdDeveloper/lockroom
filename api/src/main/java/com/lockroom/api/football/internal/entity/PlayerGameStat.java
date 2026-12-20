package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "player_game_stat")
@IdClass(PlayerGameStatId.class)
public class PlayerGameStat {
    @Id
    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Id
    @Column(name = "player_id", nullable = false, updatable = false)
    private UUID playerId;

    @Id
    @Column(name = "stat_code", nullable = false, updatable = false, columnDefinition = "text")
    private String statCode;

    @Column(name = "value", nullable = false, precision = 12, scale = 4)
    private BigDecimal value;

    @Column(name = "source_revision", nullable = false)
    private Long sourceRevision;

    @Column(name = "final", nullable = false)
    private Boolean finalStat;

    @Column(name = "recorded_at", nullable = false, columnDefinition = "timestamptz")
    private Instant recordedAt;

    protected PlayerGameStat() {}

    public PlayerGameStat(UUID gameId,
                          UUID playerId,
                          String statCode,
                          BigDecimal value,
                          Long sourceRevision,
                          Boolean finalStat,
                          Instant recordedAt) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.statCode = statCode;
        this.value = value;
        this.sourceRevision = sourceRevision;
        this.finalStat = finalStat;
        this.recordedAt = recordedAt;
    }

    public UUID getGameId() { return gameId; }

    public UUID getPlayerId() { return playerId; }

    public String getStatCode() { return statCode; }

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }

    public Long getSourceRevision() { return sourceRevision; }
    public void setSourceRevision(Long sourceRevision) { this.sourceRevision = sourceRevision; }

    public Boolean getFinalStat() { return finalStat; }
    public void setFinalStat(Boolean finalStat) { this.finalStat = finalStat; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }

}
