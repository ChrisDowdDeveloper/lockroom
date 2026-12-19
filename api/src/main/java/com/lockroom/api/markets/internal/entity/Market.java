package com.lockroom.api.markets.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "market")
public class Market {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "season_id", nullable = false)
    private UUID seasonId;

    @Column(name = "game_id", nullable = true)
    private UUID gameId;

    @Column(name = "player_id", nullable = true)
    private UUID playerId;

    @Column(name = "team_id", nullable = true)
    private UUID teamId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "kind", nullable = false, columnDefinition = "text")
    private Kind kind;

    @Column(name = "stat_code", nullable = true, columnDefinition = "text")
    private String statCode;

    @Column(name = "period", nullable = false, columnDefinition = "text")
    private String period;

    @Column(name = "rules_key", nullable = false, columnDefinition = "text")
    private String rulesKey;

    @Column(name = "contract_key", nullable = false, columnDefinition = "text")
    private String contractKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "result_revision", nullable = false)
    private Long resultRevision = 0L;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected Market() {}

    public Market(UUID seasonId,
            Kind kind,
            String period,
            String rulesKey,
            String contractKey,
            Status status,
            Instant createdAt) {
        this.seasonId = seasonId;
        this.kind = kind;
        this.period = period;
        this.rulesKey = rulesKey;
        this.contractKey = contractKey;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }

    public UUID getSeasonId() { return seasonId; }
    public void setSeasonId(UUID seasonId) { this.seasonId = seasonId; }

    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public UUID getTeamId() { return teamId; }
    public void setTeamId(UUID teamId) { this.teamId = teamId; }

    public Kind getKind() { return kind; }
    public void setKind(Kind kind) { this.kind = kind; }

    public String getStatCode() { return statCode; }
    public void setStatCode(String statCode) { this.statCode = statCode; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public String getRulesKey() { return rulesKey; }
    public void setRulesKey(String rulesKey) { this.rulesKey = rulesKey; }

    public String getContractKey() { return contractKey; }
    public void setContractKey(String contractKey) { this.contractKey = contractKey; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Long getResultRevision() { return resultRevision; }
    public void setResultRevision(Long resultRevision) { this.resultRevision = resultRevision; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public enum Kind {
        MONEYLINE, SPREAD, TOTAL, PLAYER_PROP, FUTURE, OTHER
    }

    public enum Status {
        OPEN, LOCKED, SETTLED, VOID
    }

}
