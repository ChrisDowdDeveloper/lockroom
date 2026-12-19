package com.lockroom.api.picks.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "super_bowl_grade_revision")
@Immutable
@IdClass(SuperBowlGradeRevisionId.class)
public class SuperBowlGradeRevision {
    @Id
    @Column(name = "pick_id", nullable = false, updatable = false)
    private UUID pickId;

    @Id
    @Column(name = "result_revision", nullable = false, updatable = false)
    private Long resultRevision;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "result", nullable = false, columnDefinition = "text")
    private Result result;

    @Column(name = "points", nullable = true)
    private Integer points;

    @Column(name = "graded_at", nullable = false, columnDefinition = "timestamptz")
    private Instant gradedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "scoring_snapshot", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> scoringSnapshot;

    protected SuperBowlGradeRevision() {}

    public SuperBowlGradeRevision(UUID pickId,
            Long resultRevision,
            Result result,
            Integer points,
            Instant gradedAt,
            Map<String, Object> scoringSnapshot) {
        this.pickId = pickId;
        this.resultRevision = resultRevision;
        this.result = result;
        this.points = points;
        this.gradedAt = gradedAt;
        this.scoringSnapshot = scoringSnapshot;
    }

    public UUID getPickId() { return pickId; }

    public Long getResultRevision() { return resultRevision; }

    public Result getResult() { return result; }

    public Integer getPoints() { return points; }

    public Instant getGradedAt() { return gradedAt; }

    public Map<String, Object> getScoringSnapshot() { return scoringSnapshot; }

    public enum Result {
        WON, LOST, VOID, PENDING
    }

}
