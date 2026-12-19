package com.lockroom.api.standings.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class GroupWeekResultId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID groupSeasonId;
    public UUID weekId;

    public GroupWeekResultId() {}

    public GroupWeekResultId(UUID groupSeasonId, UUID weekId) {
        this.groupSeasonId = groupSeasonId;
        this.weekId = weekId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GroupWeekResultId that)) return false;
        return Objects.equals(groupSeasonId, that.groupSeasonId)
                && Objects.equals(weekId, that.weekId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupSeasonId, weekId);
    }
}
