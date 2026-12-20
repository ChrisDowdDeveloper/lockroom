package com.lockroom.api.markets.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "market_outcome")
public class MarketOutcome {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "market_id", nullable = false)
    private UUID marketId;

    @Column(name = "side_code", nullable = false, columnDefinition = "text")
    private String sideCode;

    @Column(name = "team_id", nullable = true)
    private UUID teamId;

    @Column(name = "player_id", nullable = true)
    private UUID playerId;

    @Column(name = "outcome_key", nullable = false, columnDefinition = "text")
    private String outcomeKey;

    @Column(name = "label", nullable = false, columnDefinition = "text")
    private String label;

    protected MarketOutcome() {}

    public MarketOutcome(UUID marketId,
            String sideCode,
            String outcomeKey,
            String label) {
        this.marketId = marketId;
        this.sideCode = sideCode;
        this.outcomeKey = outcomeKey;
        this.label = label;
    }

    public UUID getId() { return id; }

    public UUID getMarketId() { return marketId; }
    public void setMarketId(UUID marketId) { this.marketId = marketId; }

    public String getSideCode() { return sideCode; }
    public void setSideCode(String sideCode) { this.sideCode = sideCode; }

    public UUID getTeamId() { return teamId; }
    public void setTeamId(UUID teamId) { this.teamId = teamId; }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public String getOutcomeKey() { return outcomeKey; }
    public void setOutcomeKey(String outcomeKey) { this.outcomeKey = outcomeKey; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

}
