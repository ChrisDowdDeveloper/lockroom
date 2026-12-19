package com.lockroom.api.standings.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "weekly_tiebreaker")
@IdClass(WeeklyTiebreakerId.class)
public class WeeklyTiebreaker {
    @Id
    @Column(name = "group_season_id", nullable = false, updatable = false)
    private UUID groupSeasonId;

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Id
    @Column(name = "week_id", nullable = false, updatable = false)
    private UUID weekId;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "predicted_total", nullable = false)
    private Integer predictedTotal;

    @Column(name = "submitted_at", nullable = false, columnDefinition = "timestamptz")
    private Instant submittedAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
    private Instant updatedAt;

    protected WeeklyTiebreaker() {}

    public WeeklyTiebreaker(UUID groupSeasonId,
            UUID userId,
            UUID seasonId,
            UUID weekId,
            UUID gameId,
            Integer predictedTotal,
            Instant submittedAt,
            Instant updatedAt) {
        this.groupSeasonId = groupSeasonId;
        this.userId = userId;
        this.seasonId = seasonId;
        this.weekId = weekId;
        this.gameId = gameId;
        this.predictedTotal = predictedTotal;
        this.submittedAt = submittedAt;
        this.updatedAt = updatedAt;
    }

    public UUID getGroupSeasonId() { return groupSeasonId; }

    public UUID getUserId() { return userId; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public UUID getWeekId() { return weekId; }

    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public Integer getPredictedTotal() { return predictedTotal; }
    public void setPredictedTotal(Integer predictedTotal) { this.predictedTotal = predictedTotal; }

    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

}
