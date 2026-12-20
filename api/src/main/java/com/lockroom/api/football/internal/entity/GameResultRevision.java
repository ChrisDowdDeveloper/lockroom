package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "game_result_revision")
@Immutable
@IdClass(GameResultRevisionId.class)
public class GameResultRevision {
    @Id
    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Id
    @Column(name = "revision", nullable = false, updatable = false)
    private Long revision;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "home_score", nullable = true)
    private Integer homeScore;

    @Column(name = "away_score", nullable = true)
    private Integer awayScore;

    @Column(name = "source_fingerprint", nullable = false, columnDefinition = "text")
    private String sourceFingerprint;

    @Column(name = "recorded_at", nullable = false, columnDefinition = "timestamptz")
    private Instant recordedAt;

    protected GameResultRevision() {}

    public GameResultRevision(UUID gameId,
                              Long revision,
                              Status status,
                              Integer homeScore,
                              Integer awayScore,
                              String sourceFingerprint,
                              Instant recordedAt) {
        this.gameId = gameId;
        this.revision = revision;
        this.status = status;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.sourceFingerprint = sourceFingerprint;
        this.recordedAt = recordedAt;
    }

    public UUID getGameId() { return gameId; }

    public Long getRevision() { return revision; }

    public Status getStatus() { return status; }

    public Integer getHomeScore() { return homeScore; }

    public Integer getAwayScore() { return awayScore; }

    public String getSourceFingerprint() { return sourceFingerprint; }

    public Instant getRecordedAt() { return recordedAt; }

    public enum Status {
        FINAL, CANCELLED, RETRACTED
    }

}
