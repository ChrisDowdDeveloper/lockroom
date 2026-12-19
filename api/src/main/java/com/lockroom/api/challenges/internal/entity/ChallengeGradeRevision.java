package com.lockroom.api.challenges.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "challenge_grade_revision")
@Immutable
@IdClass(ChallengeGradeRevisionId.class)
public class ChallengeGradeRevision {
    @Id
    @Column(name = "challenge_id", nullable = false, updatable = false)
    private UUID challengeId;

    @Id
    @Column(name = "market_result_revision", nullable = false, updatable = false)
    private Long marketResultRevision;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "grade", nullable = false, columnDefinition = "text")
    private Grade grade;

    @Column(name = "winner_user_id", nullable = true)
    private UUID winnerUserId;

    @Column(name = "recorded_at", nullable = false, columnDefinition = "timestamptz")
    private Instant recordedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "grade_facts", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> gradeFacts;

    protected ChallengeGradeRevision() {}

    public ChallengeGradeRevision(UUID challengeId,
                                  Long marketResultRevision,
                                  Grade grade,
                                  UUID winnerUserId,
                                  Instant recordedAt,
                                  Map<String, Object> gradeFacts) {
        this.challengeId = challengeId;
        this.marketResultRevision = marketResultRevision;
        this.grade = grade;
        this.winnerUserId = winnerUserId;
        this.recordedAt = recordedAt;
        this.gradeFacts = gradeFacts;
    }

    public UUID getChallengeId() { return challengeId; }

    public Long getMarketResultRevision() { return marketResultRevision; }

    public Grade getGrade() { return grade; }

    public UUID getWinnerUserId() { return winnerUserId; }

    public Instant getRecordedAt() { return recordedAt; }

    public Map<String, Object> getGradeFacts() { return gradeFacts; }

    public enum Grade {
        SETTLED, PUSH, VOID, RETRACTED
    }
}
