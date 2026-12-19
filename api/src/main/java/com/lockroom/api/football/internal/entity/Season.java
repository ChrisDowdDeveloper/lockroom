package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "season")
public class Season {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "regular_start_at", nullable = false, columnDefinition = "timestamptz")
    private Instant regularStartAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "champion_team_id", nullable = true)
    private UUID championTeamId;

    @Column(name = "champion_revision", nullable = false)
    private Long championRevision = 0L;

    @Column(name = "champion_finalized_at", nullable = true, columnDefinition = "timestamptz")
    private Instant championFinalizedAt;

    protected Season() {}

    public Season(Integer year,
                  Instant regularStartAt,
                  Status status) {
        this.year = year;
        this.regularStartAt = regularStartAt;
        this.status = status;
    }

    public UUID getId() { return id; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Instant getRegularStartAt() { return regularStartAt; }
    public void setRegularStartAt(Instant regularStartAt) { this.regularStartAt = regularStartAt; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public UUID getChampionTeamId() { return championTeamId; }
    public void setChampionTeamId(UUID championTeamId) { this.championTeamId = championTeamId; }

    public Long getChampionRevision() { return championRevision; }
    public void setChampionRevision(Long championRevision) { this.championRevision = championRevision; }

    public Instant getChampionFinalizedAt() { return championFinalizedAt; }
    public void setChampionFinalizedAt(Instant championFinalizedAt) { this.championFinalizedAt = championFinalizedAt; }

    public enum Status {
        UPCOMING, ACTIVE, FINAL
    }

}
