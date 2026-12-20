package com.lockroom.api.groups.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class GroupSeasonMemberId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID groupSeasonId;
    public UUID userId;

    public GroupSeasonMemberId() {}

    public GroupSeasonMemberId(UUID groupSeasonId, UUID userId) {
        this.groupSeasonId = groupSeasonId;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GroupSeasonMemberId that)) return false;
        return Objects.equals(groupSeasonId, that.groupSeasonId)
                && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupSeasonId, userId);
    }
}
