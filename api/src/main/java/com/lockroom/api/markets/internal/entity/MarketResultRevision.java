package com.lockroom.api.markets.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "market_result_revision")
@Immutable
@IdClass(MarketResultRevisionId.class)
public class MarketResultRevision {
    @Id
    @Column(name = "market_id", nullable = false, updatable = false)
    private UUID marketId;

    @Id
    @Column(name = "revision", nullable = false, updatable = false)
    private Long revision;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "state", nullable = false, columnDefinition = "text")
    private State state;

    @Column(name = "result_value", nullable = true, precision = 12, scale = 4)
    private BigDecimal resultValue;

    @Column(name = "winning_outcome_id", nullable = true)
    private UUID winningOutcomeId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "facts", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> facts;

    @Column(name = "source_fingerprint", nullable = false, columnDefinition = "text")
    private String sourceFingerprint;

    @Column(name = "rules_version", nullable = false, columnDefinition = "text")
    private String rulesVersion;

    @Column(name = "recorded_at", nullable = false, columnDefinition = "timestamptz")
    private Instant recordedAt;

    protected MarketResultRevision() {}

    public MarketResultRevision(UUID marketId,
            Long revision,
            State state,
            BigDecimal resultValue,
            UUID winningOutcomeId,
            Map<String, Object> facts,
            String sourceFingerprint,
            String rulesVersion,
            Instant recordedAt) {
        this.marketId = marketId;
        this.revision = revision;
        this.state = state;
        this.resultValue = resultValue;
        this.winningOutcomeId = winningOutcomeId;
        this.facts = facts;
        this.sourceFingerprint = sourceFingerprint;
        this.rulesVersion = rulesVersion;
        this.recordedAt = recordedAt;
    }

    public UUID getMarketId() { return marketId; }

    public Long getRevision() { return revision; }

    public State getState() { return state; }

    public BigDecimal getResultValue() { return resultValue; }

    public UUID getWinningOutcomeId() { return winningOutcomeId; }

    public Map<String, Object> getFacts() { return facts; }

    public String getSourceFingerprint() { return sourceFingerprint; }

    public String getRulesVersion() { return rulesVersion; }

    public Instant getRecordedAt() { return recordedAt; }

    public enum State {
        SETTLED, VOID, RETRACTED
    }

}
