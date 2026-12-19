package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "week")
public class Week {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "phase", nullable = false, columnDefinition = "text")
    private Phase phase;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Column(name = "sequence", nullable = false)
    private Integer sequence;

    @Column(name = "starts_at", nullable = false, columnDefinition = "timestamptz")
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false, columnDefinition = "timestamptz")
    private Instant endsAt;

    @Column(name = "schedule_complete", nullable = false)
    private Boolean scheduleComplete;

    @Column(name = "schedule_revision", nullable = false)
    private Long scheduleRevision;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    protected Week() {}

    public Week(UUID seasonId,
                Phase phase,
                Integer weekNumber,
                Integer sequence,
                Instant startsAt,
                Instant endsAt,
                Boolean scheduleComplete,
                Long scheduleRevision,
                Status status) {
        this.seasonId = seasonId;
        this.phase = phase;
        this.weekNumber = weekNumber;
        this.sequence = sequence;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.scheduleComplete = scheduleComplete;
        this.scheduleRevision = scheduleRevision;
        this.status = status;
    }

    public UUID getId() { return id; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = phase; }

    public Integer getWeekNumber() { return weekNumber; }
    public void setWeekNumber(Integer weekNumber) { this.weekNumber = weekNumber; }

    public Integer getSequence() { return sequence; }
    public void setSequence(Integer sequence) { this.sequence = sequence; }

    public Instant getStartsAt() { return startsAt; }
    public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }

    public Instant getEndsAt() { return endsAt; }
    public void setEndsAt(Instant endsAt) { this.endsAt = endsAt; }

    public Boolean getScheduleComplete() { return scheduleComplete; }
    public void setScheduleComplete(Boolean scheduleComplete) { this.scheduleComplete = scheduleComplete; }

    public Long getScheduleRevision() { return scheduleRevision; }
    public void setScheduleRevision(Long scheduleRevision) { this.scheduleRevision = scheduleRevision; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public enum Phase {
        REGULAR, POSTSEASON
    }

    public enum Status {
        UPCOMING, ACTIVE, FINAL
    }

}
