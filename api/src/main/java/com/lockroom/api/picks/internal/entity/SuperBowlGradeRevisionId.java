package com.lockroom.api.picks.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class SuperBowlGradeRevisionId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID pickId;
    public Long resultRevision;

    public SuperBowlGradeRevisionId() {}

    public SuperBowlGradeRevisionId(UUID pickId, Long resultRevision) {
        this.pickId = pickId;
        this.resultRevision = resultRevision;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof SuperBowlGradeRevisionId that)) return false;
        return Objects.equals(pickId, that.pickId)
                && Objects.equals(resultRevision, that.resultRevision);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pickId, resultRevision);
    }
}
