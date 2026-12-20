package com.lockroom.api.standings.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "group_week_result")
@IdClass(GroupWeekResultId.class)
public class GroupWeekResult {
    @Id
    @Column(name = "group_season_id", nullable = false, updatable = false)
    private UUID groupSeasonId;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Id
    @Column(name = "week_id", nullable = false, updatable = false)
    private UUID weekId;

    @Column(name = "award_revision", nullable = false)
    private Long awardRevision;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "input_fingerprint", nullable = false, columnDefinition = "text")
    private String inputFingerprint;

    @Column(name = "finalized_at", nullable = true, columnDefinition = "timestamptz")
    private Instant finalizedAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
    private Instant updatedAt;

    protected GroupWeekResult() {}

    public GroupWeekResult(UUID groupSeasonId,
            UUID seasonId,
            UUID weekId,
            Long awardRevision,
            Status status,
            String inputFingerprint,
            Instant updatedAt) {
        this.groupSeasonId = groupSeasonId;
        this.seasonId = seasonId;
        this.weekId = weekId;
        this.awardRevision = awardRevision;
        this.status = status;
        this.inputFingerprint = inputFingerprint;
        this.updatedAt = updatedAt;
    }

    public UUID getGroupSeasonId() { return groupSeasonId; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public UUID getWeekId() { return weekId; }

    public Long getAwardRevision() { return awardRevision; }
    public void setAwardRevision(Long awardRevision) { this.awardRevision = awardRevision; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getInputFingerprint() { return inputFingerprint; }
    public void setInputFingerprint(String inputFingerprint) { this.inputFingerprint = inputFingerprint; }

    public Instant getFinalizedAt() { return finalizedAt; }
    public void setFinalizedAt(Instant finalizedAt) { this.finalizedAt = finalizedAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public enum Status {
        WAITING, FINAL
    }

}
