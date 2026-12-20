package com.lockroom.api.standings.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "group_week_award")
@Immutable
@IdClass(GroupWeekAwardId.class)
public class GroupWeekAward {
    @Id
    @Column(name = "group_season_id", nullable = false, updatable = false)
    private UUID groupSeasonId;

    @Id
    @Column(name = "week_id", nullable = false, updatable = false)
    private UUID weekId;

    @Id
    @Column(name = "award_revision", nullable = false, updatable = false)
    private Long awardRevision;

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "points", nullable = false)
    private Integer points;

    @Column(name = "tiebreak_error", nullable = true)
    private Integer tiebreakError;

    @Column(name = "awarded_at", nullable = false, columnDefinition = "timestamptz")
    private Instant awardedAt;

    protected GroupWeekAward() {}

    public GroupWeekAward(UUID groupSeasonId,
            UUID weekId,
            Long awardRevision,
            UUID userId,
            Integer points,
            Integer tiebreakError,
            Instant awardedAt) {
        this.groupSeasonId = groupSeasonId;
        this.weekId = weekId;
        this.awardRevision = awardRevision;
        this.userId = userId;
        this.points = points;
        this.tiebreakError = tiebreakError;
        this.awardedAt = awardedAt;
    }

    public UUID getGroupSeasonId() { return groupSeasonId; }

    public UUID getWeekId() { return weekId; }

    public Long getAwardRevision() { return awardRevision; }

    public UUID getUserId() { return userId; }

    public Integer getPoints() { return points; }

    public Integer getTiebreakError() { return tiebreakError; }

    public Instant getAwardedAt() { return awardedAt; }

}
