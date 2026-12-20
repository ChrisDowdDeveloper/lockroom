package com.lockroom.api.odds.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class UserSportsbookPreferenceId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID userId;
    public UUID sportsbookId;

    public UserSportsbookPreferenceId() {}

    public UserSportsbookPreferenceId(UUID userId, UUID sportsbookId) {
        this.userId = userId;
        this.sportsbookId = sportsbookId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof UserSportsbookPreferenceId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(sportsbookId, that.sportsbookId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, sportsbookId);
    }
}
