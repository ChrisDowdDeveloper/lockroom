package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "game")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Column(name = "week_id", nullable = false)
    private UUID weekId;

    @Column(name = "home_team_id", nullable = false)
    private UUID homeTeamId;

    @Column(name = "away_team_id", nullable = false)
    private UUID awayTeamId;

    @Column(name = "kickoff_at", nullable = false, columnDefinition = "timestamptz")
    private Instant kickoffAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "schedule_revision", nullable = false)
    private Long scheduleRevision;

    @Column(name = "result_revision", nullable = false)
    private Long resultRevision = 0L;

    @Column(name = "revealed_at", nullable = true, columnDefinition = "timestamptz")
    private Instant revealedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "provider_keys", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> providerKeys;

    @Column(name = "home_score", nullable = true)
    private Integer homeScore;

    @Column(name = "away_score", nullable = true)
    private Integer awayScore;

    @Column(name = "stats_complete", nullable = false)
    private Boolean statsComplete;

    @Column(name = "stats_revision", nullable = false)
    private Long statsRevision = 0L;

    protected Game() {}

    public Game(UUID seasonId,
                UUID weekId,
                UUID homeTeamId,
                UUID awayTeamId,
                Instant kickoffAt,
                Status status,
                Long scheduleRevision,
                Map<String, Object> providerKeys,
                Boolean statsComplete) {
        this.seasonId = seasonId;
        this.weekId = weekId;
        this.homeTeamId = homeTeamId;
        this.awayTeamId = awayTeamId;
        this.kickoffAt = kickoffAt;
        this.status = status;
        this.scheduleRevision = scheduleRevision;
        this.providerKeys = providerKeys;
        this.statsComplete = statsComplete;
    }

    public UUID getId() { return id; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public UUID getWeekId() { return weekId; }
    public void setWeekId(UUID weekId) { this.weekId = weekId; }

    public UUID getHomeTeamId() { return homeTeamId; }
    public void setHomeTeamId(UUID homeTeamId) { this.homeTeamId = homeTeamId; }

    public UUID getAwayTeamId() { return awayTeamId; }
    public void setAwayTeamId(UUID awayTeamId) { this.awayTeamId = awayTeamId; }

    public Instant getKickoffAt() { return kickoffAt; }
    public void setKickoffAt(Instant kickoffAt) { this.kickoffAt = kickoffAt; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Long getScheduleRevision() { return scheduleRevision; }
    public void setScheduleRevision(Long scheduleRevision) { this.scheduleRevision = scheduleRevision; }

    public Long getResultRevision() { return resultRevision; }
    public void setResultRevision(Long resultRevision) { this.resultRevision = resultRevision; }

    public Instant getRevealedAt() { return revealedAt; }
    public void setRevealedAt(Instant revealedAt) { this.revealedAt = revealedAt; }

    public Map<String, Object> getProviderKeys() { return providerKeys; }
    public void setProviderKeys(Map<String, Object> providerKeys) { this.providerKeys = providerKeys; }

    public Integer getHomeScore() { return homeScore; }
    public void setHomeScore(Integer homeScore) { this.homeScore = homeScore; }

    public Integer getAwayScore() { return awayScore; }
    public void setAwayScore(Integer awayScore) { this.awayScore = awayScore; }

    public Boolean getStatsComplete() { return statsComplete; }
    public void setStatsComplete(Boolean statsComplete) { this.statsComplete = statsComplete; }

    public Long getStatsRevision() { return statsRevision; }
    public void setStatsRevision(Long statsRevision) { this.statsRevision = statsRevision; }

    public enum Status {
        SCHEDULED, POSTPONED, IN_PROGRESS, FINAL, CANCELLED
    }

}
