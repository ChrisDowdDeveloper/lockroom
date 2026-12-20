package com.lockroom.api.standings.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class GroupWeekAwardId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID groupSeasonId;
    public UUID weekId;
    public Long awardRevision;
    public UUID userId;

    public GroupWeekAwardId() {}

    public GroupWeekAwardId(UUID groupSeasonId, UUID weekId, Long awardRevision, UUID userId) {
        this.groupSeasonId = groupSeasonId;
        this.weekId = weekId;
        this.awardRevision = awardRevision;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GroupWeekAwardId that)) return false;
        return Objects.equals(groupSeasonId, that.groupSeasonId)
                && Objects.equals(weekId, that.weekId)
                && Objects.equals(awardRevision, that.awardRevision)
                && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupSeasonId, weekId, awardRevision, userId);
    }
}
