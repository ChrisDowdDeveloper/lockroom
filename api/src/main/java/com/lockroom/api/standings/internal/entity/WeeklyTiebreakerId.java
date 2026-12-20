package com.lockroom.api.standings.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class WeeklyTiebreakerId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID groupSeasonId;
    public UUID userId;
    public UUID weekId;

    public WeeklyTiebreakerId() {}

    public WeeklyTiebreakerId(UUID groupSeasonId, UUID userId, UUID weekId) {
        this.groupSeasonId = groupSeasonId;
        this.userId = userId;
        this.weekId = weekId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof WeeklyTiebreakerId that)) return false;
        return Objects.equals(groupSeasonId, that.groupSeasonId)
                && Objects.equals(userId, that.userId)
                && Objects.equals(weekId, that.weekId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupSeasonId, userId, weekId);
    }
}
