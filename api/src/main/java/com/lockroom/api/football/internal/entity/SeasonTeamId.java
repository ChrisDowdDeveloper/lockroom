package com.lockroom.api.football.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class SeasonTeamId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID seasonId;
    public UUID teamId;

    public SeasonTeamId() {}

    public SeasonTeamId(UUID seasonId, UUID teamId) {
        this.seasonId = seasonId;
        this.teamId = teamId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof SeasonTeamId that)) return false;
        return Objects.equals(seasonId, that.seasonId)
                && Objects.equals(teamId, that.teamId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seasonId, teamId);
    }
}
