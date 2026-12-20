package com.lockroom.api.challenges.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ChallengeGradeRevisionId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID challengeId;
    public Long marketResultRevision;

    public ChallengeGradeRevisionId() {}

    public ChallengeGradeRevisionId(UUID challengeId, Long marketResultRevision) {
        this.challengeId = challengeId;
        this.marketResultRevision = marketResultRevision;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeGradeRevisionId that)) return false;
        return Objects.equals(challengeId, that.challengeId)
                && Objects.equals(marketResultRevision, that.marketResultRevision);
    }

    @Override
    public int hashCode() {
        return Objects.hash(challengeId, marketResultRevision);
    }
}
