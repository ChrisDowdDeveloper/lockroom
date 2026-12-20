package com.lockroom.api.football.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class GameResultRevisionId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID gameId;
    public Long revision;

    public GameResultRevisionId() {}

    public GameResultRevisionId(UUID gameId, Long revision) {
        this.gameId = gameId;
        this.revision = revision;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GameResultRevisionId that)) return false;
        return Objects.equals(gameId, that.gameId)
                && Objects.equals(revision, that.revision);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gameId, revision);
    }
}
