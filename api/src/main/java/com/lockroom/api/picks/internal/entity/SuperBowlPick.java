package com.lockroom.api.picks.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "super_bowl_pick")
public class SuperBowlPick {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "group_season_id", nullable = false)
    private UUID groupSeasonId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Column(name = "selected_team_id", nullable = false)
    private UUID selectedTeamId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "points_awarded", nullable = true)
    private Integer pointsAwarded;

    @Column(name = "graded_at", nullable = true, columnDefinition = "timestamptz")
    private Instant gradedAt;

    @Column(name = "result_revision", nullable = true)
    private Long resultRevision;

    @Column(name = "submitted_at", nullable = false, columnDefinition = "timestamptz")
    private Instant submittedAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
    private Instant updatedAt;

    protected SuperBowlPick() {}

    public SuperBowlPick(UUID groupSeasonId,
            UUID userId,
            UUID seasonId,
            UUID selectedTeamId,
            Status status,
            Instant submittedAt,
            Instant updatedAt) {
        this.groupSeasonId = groupSeasonId;
        this.userId = userId;
        this.seasonId = seasonId;
        this.selectedTeamId = selectedTeamId;
        this.status = status;
        this.submittedAt = submittedAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() { return id; }

    public UUID getGroupSeasonId() { return groupSeasonId; }
    public void setGroupSeasonId(UUID groupSeasonId) { this.groupSeasonId = groupSeasonId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public UUID getSelectedTeamId() { return selectedTeamId; }
    public void setSelectedTeamId(UUID selectedTeamId) { this.selectedTeamId = selectedTeamId; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getPointsAwarded() { return pointsAwarded; }
    public void setPointsAwarded(Integer pointsAwarded) { this.pointsAwarded = pointsAwarded; }

    public Instant getGradedAt() { return gradedAt; }
    public void setGradedAt(Instant gradedAt) { this.gradedAt = gradedAt; }

    public Long getResultRevision() { return resultRevision; }
    public void setResultRevision(Long resultRevision) { this.resultRevision = resultRevision; }

    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public enum Status {
        PENDING, WON, LOST, VOID
    }

}
