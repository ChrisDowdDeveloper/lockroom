package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "season_team")
@IdClass(SeasonTeamId.class)
public class SeasonTeam {
    @Id
    @Column(name = "season_id", nullable = false, updatable = false)
    private UUID seasonId;

    @Id
    @Column(name = "team_id", nullable = false, updatable = false)
    private UUID teamId;

    protected SeasonTeam() {}

    public SeasonTeam(UUID seasonId,
                      UUID teamId) {
        this.seasonId = seasonId;
        this.teamId = teamId;
    }

    public UUID getSeasonId() { return seasonId; }

    public UUID getTeamId() { return teamId; }

}
