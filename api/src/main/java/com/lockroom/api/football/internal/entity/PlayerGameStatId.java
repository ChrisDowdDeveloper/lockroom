package com.lockroom.api.football.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class PlayerGameStatId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID gameId;
    public UUID playerId;
    public String statCode;

    public PlayerGameStatId() {}

    public PlayerGameStatId(UUID gameId, UUID playerId, String statCode) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.statCode = statCode;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof PlayerGameStatId that)) return false;
        return Objects.equals(gameId, that.gameId)
                && Objects.equals(playerId, that.playerId)
                && Objects.equals(statCode, that.statCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gameId, playerId, statCode);
    }
}
