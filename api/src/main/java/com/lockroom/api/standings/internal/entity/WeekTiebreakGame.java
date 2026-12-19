package com.lockroom.api.standings.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "week_tiebreak_game")
public class WeekTiebreakGame {
    @Id
    @Column(name = "week_id", nullable = false, updatable = false)
    private UUID weekId;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "designated_at", nullable = false, columnDefinition = "timestamptz")
    private Instant designatedAt;

    @Column(name = "frozen_at", nullable = true, columnDefinition = "timestamptz")
    private Instant frozenAt;

    protected WeekTiebreakGame() {}

    public WeekTiebreakGame(UUID weekId,
            UUID seasonId,
            UUID gameId,
            Instant designatedAt) {
        this.weekId = weekId;
        this.seasonId = seasonId;
        this.gameId = gameId;
        this.designatedAt = designatedAt;
    }

    public UUID getWeekId() { return weekId; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public Instant getDesignatedAt() { return designatedAt; }
    public void setDesignatedAt(Instant designatedAt) { this.designatedAt = designatedAt; }

    public Instant getFrozenAt() { return frozenAt; }
    public void setFrozenAt(Instant frozenAt) { this.frozenAt = frozenAt; }

}
