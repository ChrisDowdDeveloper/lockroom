package com.lockroom.api.odds.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "odds_quote")
public class OddsQuote {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "sportsbook_id", nullable = false)
    private UUID sportsbookId;

    @Column(name = "outcome_id", nullable = false)
    private UUID outcomeId;

    @Column(name = "line", nullable = true, precision = 12, scale = 4)
    private BigDecimal line;

    @Column(name = "american_price", nullable = false)
    private Integer americanPrice;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "source_key", nullable = false, columnDefinition = "text")
    private String sourceKey;

    @Column(name = "observed_at", nullable = false, columnDefinition = "timestamptz")
    private Instant observedAt;

    @Column(name = "received_at", nullable = false, columnDefinition = "timestamptz")
    private Instant receivedAt;

    @Column(name = "expires_at", nullable = true, columnDefinition = "timestamptz")
    private Instant expiresAt;

    protected OddsQuote() {}

    public OddsQuote(UUID sportsbookId,
            UUID outcomeId,
            Integer americanPrice,
            Status status,
            String sourceKey,
            Instant observedAt,
            Instant receivedAt) {
        this.sportsbookId = sportsbookId;
        this.outcomeId = outcomeId;
        this.americanPrice = americanPrice;
        this.status = status;
        this.sourceKey = sourceKey;
        this.observedAt = observedAt;
        this.receivedAt = receivedAt;
    }

    public UUID getId() { return id; }

    public UUID getSportsbookId() { return sportsbookId; }
    public void setSportsbookId(UUID sportsbookId) { this.sportsbookId = sportsbookId; }

    public UUID getOutcomeId() { return outcomeId; }
    public void setOutcomeId(UUID outcomeId) { this.outcomeId = outcomeId; }

    public BigDecimal getLine() { return line; }
    public void setLine(BigDecimal line) { this.line = line; }

    public Integer getAmericanPrice() { return americanPrice; }
    public void setAmericanPrice(Integer americanPrice) { this.americanPrice = americanPrice; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getSourceKey() { return sourceKey; }
    public void setSourceKey(String sourceKey) { this.sourceKey = sourceKey; }

    public Instant getObservedAt() { return observedAt; }
    public void setObservedAt(Instant observedAt) { this.observedAt = observedAt; }

    public Instant getReceivedAt() { return receivedAt; }
    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public enum Status {
        ACTIVE, SUSPENDED, STALE
    }

}
