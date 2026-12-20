package com.lockroom.api.challenges.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "challenge")
public class Challenge {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "group_season_id", nullable = false)
    private UUID groupSeasonId;

    @Column(name = "challenger_user_id", nullable = false)
    private UUID challengerUserId;

    @Column(name = "opponent_user_id", nullable = false)
    private UUID opponentUserId;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "market_id", nullable = false)
    private UUID marketId;

    @Column(name = "challenger_outcome_id", nullable = false)
    private UUID challengerOutcomeId;

    @Column(name = "opponent_outcome_id", nullable = false)
    private UUID opponentOutcomeId;

    @Column(name = "sportsbook_id", nullable = false)
    private UUID sportsbookId;

    @Column(name = "challenger_line", nullable = true, precision = 12, scale = 4)
    private BigDecimal challengerLine;

    @Column(name = "opponent_line", nullable = true, precision = 12, scale = 4)
    private BigDecimal opponentLine;

    @Column(name = "challenger_price", nullable = false)
    private Integer challengerPrice;

    @Column(name = "opponent_price", nullable = false)
    private Integer opponentPrice;

    @Column(name = "quoted_at", nullable = false, columnDefinition = "timestamptz")
    private Instant quotedAt;

    @Column(name = "challenger_quote_observed_at", nullable = false, columnDefinition = "timestamptz")
    private Instant challengerQuoteObservedAt;

    @Column(name = "opponent_quote_observed_at", nullable = false, columnDefinition = "timestamptz")
    private Instant opponentQuoteObservedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "contract_snapshot", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> contractSnapshot;

    @Column(name = "rules_version", nullable = false, columnDefinition = "text")
    private String rulesVersion;

    @Column(name = "expires_at", nullable = false, columnDefinition = "timestamptz")
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "accepted_at", nullable = true, columnDefinition = "timestamptz")
    private Instant acceptedAt;

    @Column(name = "winner_user_id", nullable = true)
    private UUID winnerUserId;

    @Column(name = "result_revision", nullable = true)
    private Long resultRevision;

    @Column(name = "settled_at", nullable = true, columnDefinition = "timestamptz")
    private Instant settledAt;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected Challenge() {}

    public Challenge(UUID groupSeasonId,
                     UUID challengerUserId,
                     UUID opponentUserId,
                     UUID gameId,
                     UUID marketId,
                     UUID challengerOutcomeId,
                     UUID opponentOutcomeId,
                     UUID sportsbookId,
                     Integer challengerPrice,
                     Integer opponentPrice,
                     Instant quotedAt,
                     Instant challengerQuoteObservedAt,
                     Instant opponentQuoteObservedAt,
                     Map<String, Object> contractSnapshot,
                     String rulesVersion,
                     Instant expiresAt,
                     Status status,
                     Instant createdAt) {
        this.groupSeasonId = groupSeasonId;
        this.challengerUserId = challengerUserId;
        this.opponentUserId = opponentUserId;
        this.gameId = gameId;
        this.marketId = marketId;
        this.challengerOutcomeId = challengerOutcomeId;
        this.opponentOutcomeId = opponentOutcomeId;
        this.sportsbookId = sportsbookId;
        this.challengerPrice = challengerPrice;
        this.opponentPrice = opponentPrice;
        this.quotedAt = quotedAt;
        this.challengerQuoteObservedAt = challengerQuoteObservedAt;
        this.opponentQuoteObservedAt = opponentQuoteObservedAt;
        this.contractSnapshot = contractSnapshot;
        this.rulesVersion = rulesVersion;
        this.expiresAt = expiresAt;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }

    public UUID getGroupSeasonId() { return groupSeasonId; }
    public void setGroupSeasonId(UUID groupSeasonId) { this.groupSeasonId = groupSeasonId; }

    public UUID getChallengerUserId() { return challengerUserId; }
    public void setChallengerUserId(UUID challengerUserId) { this.challengerUserId = challengerUserId; }

    public UUID getOpponentUserId() { return opponentUserId; }
    public void setOpponentUserId(UUID opponentUserId) { this.opponentUserId = opponentUserId; }

    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public UUID getMarketId() { return marketId; }
    public void setMarketId(UUID marketId) { this.marketId = marketId; }

    public UUID getChallengerOutcomeId() { return challengerOutcomeId; }
    public void setChallengerOutcomeId(UUID challengerOutcomeId) { this.challengerOutcomeId = challengerOutcomeId; }

    public UUID getOpponentOutcomeId() { return opponentOutcomeId; }
    public void setOpponentOutcomeId(UUID opponentOutcomeId) { this.opponentOutcomeId = opponentOutcomeId; }

    public UUID getSportsbookId() { return sportsbookId; }
    public void setSportsbookId(UUID sportsbookId) { this.sportsbookId = sportsbookId; }

    public BigDecimal getChallengerLine() { return challengerLine; }
    public void setChallengerLine(BigDecimal challengerLine) { this.challengerLine = challengerLine; }

    public BigDecimal getOpponentLine() { return opponentLine; }
    public void setOpponentLine(BigDecimal opponentLine) { this.opponentLine = opponentLine; }

    public Integer getChallengerPrice() { return challengerPrice; }
    public void setChallengerPrice(Integer challengerPrice) { this.challengerPrice = challengerPrice; }

    public Integer getOpponentPrice() { return opponentPrice; }
    public void setOpponentPrice(Integer opponentPrice) { this.opponentPrice = opponentPrice; }

    public Instant getQuotedAt() { return quotedAt; }
    public void setQuotedAt(Instant quotedAt) { this.quotedAt = quotedAt; }

    public Instant getChallengerQuoteObservedAt() { return challengerQuoteObservedAt; }
    public void setChallengerQuoteObservedAt(Instant challengerQuoteObservedAt) { this.challengerQuoteObservedAt = challengerQuoteObservedAt; }

    public Instant getOpponentQuoteObservedAt() { return opponentQuoteObservedAt; }
    public void setOpponentQuoteObservedAt(Instant opponentQuoteObservedAt) { this.opponentQuoteObservedAt = opponentQuoteObservedAt; }

    public Map<String, Object> getContractSnapshot() { return contractSnapshot; }
    public void setContractSnapshot(Map<String, Object> contractSnapshot) { this.contractSnapshot = contractSnapshot; }

    public String getRulesVersion() { return rulesVersion; }
    public void setRulesVersion(String rulesVersion) { this.rulesVersion = rulesVersion; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Instant getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(Instant acceptedAt) { this.acceptedAt = acceptedAt; }

    public UUID getWinnerUserId() { return winnerUserId; }
    public void setWinnerUserId(UUID winnerUserId) { this.winnerUserId = winnerUserId; }

    public Long getResultRevision() { return resultRevision; }
    public void setResultRevision(Long resultRevision) { this.resultRevision = resultRevision; }

    public Instant getSettledAt() { return settledAt; }
    public void setSettledAt(Instant settledAt) { this.settledAt = settledAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public enum Status {
        PENDING, ACCEPTED, DECLINED, CANCELLED, EXPIRED, SETTLED, PUSH, VOID
    }
}
