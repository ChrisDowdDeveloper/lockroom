package com.lockroom.api.predictions.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "model_prediction")
@Immutable
public class ModelPrediction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "market_id", nullable = false)
    private UUID marketId;

    @Column(name = "outcome_id", nullable = false)
    private UUID outcomeId;

    @Column(name = "reference_line", nullable = true, precision = 12, scale = 4)
    private BigDecimal referenceLine;

    @Column(name = "reference_book_id", nullable = true)
    private UUID referenceBookId;

    @Column(name = "reference_price", nullable = true)
    private Integer referencePrice;

    @Column(name = "model_version", nullable = false, columnDefinition = "text")
    private String modelVersion;

    @Column(name = "run_key", nullable = false, columnDefinition = "text")
    private String runKey;

    @Column(name = "input_fingerprint", nullable = false, columnDefinition = "text")
    private String inputFingerprint;

    @Column(name = "input_data_as_of", nullable = false, columnDefinition = "timestamptz")
    private Instant inputDataAsOf;

    @Column(name = "predicted_at", nullable = false, columnDefinition = "timestamptz")
    private Instant predictedAt;

    @Column(name = "win_probability", nullable = false, precision = 9, scale = 8)
    private BigDecimal winProbability;

    @Column(name = "push_probability", nullable = false, precision = 9, scale = 8)
    private BigDecimal pushProbability;

    @Column(name = "loss_probability", nullable = false, precision = 9, scale = 8)
    private BigDecimal lossProbability;

    @Column(name = "fair_line", nullable = true, precision = 12, scale = 4)
    private BigDecimal fairLine;

    @Column(name = "confidence", nullable = true, precision = 9, scale = 8)
    private BigDecimal confidence;

    @Column(name = "explanation", nullable = true, columnDefinition = "text")
    private String explanation;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    protected ModelPrediction() {}

    public ModelPrediction(UUID marketId,
            UUID outcomeId,
            BigDecimal referenceLine,
            UUID referenceBookId,
            Integer referencePrice,
            String modelVersion,
            String runKey,
            String inputFingerprint,
            Instant inputDataAsOf,
            Instant predictedAt,
            BigDecimal winProbability,
            BigDecimal pushProbability,
            BigDecimal lossProbability,
            BigDecimal fairLine,
            BigDecimal confidence,
            String explanation,
            Map<String, Object> metadata) {
        this.marketId = marketId;
        this.outcomeId = outcomeId;
        this.referenceLine = referenceLine;
        this.referenceBookId = referenceBookId;
        this.referencePrice = referencePrice;
        this.modelVersion = modelVersion;
        this.runKey = runKey;
        this.inputFingerprint = inputFingerprint;
        this.inputDataAsOf = inputDataAsOf;
        this.predictedAt = predictedAt;
        this.winProbability = winProbability;
        this.pushProbability = pushProbability;
        this.lossProbability = lossProbability;
        this.fairLine = fairLine;
        this.confidence = confidence;
        this.explanation = explanation;
        this.metadata = metadata;
    }

    public UUID getId() { return id; }

    public UUID getMarketId() { return marketId; }

    public UUID getOutcomeId() { return outcomeId; }

    public BigDecimal getReferenceLine() { return referenceLine; }

    public UUID getReferenceBookId() { return referenceBookId; }

    public Integer getReferencePrice() { return referencePrice; }

    public String getModelVersion() { return modelVersion; }

    public String getRunKey() { return runKey; }

    public String getInputFingerprint() { return inputFingerprint; }

    public Instant getInputDataAsOf() { return inputDataAsOf; }

    public Instant getPredictedAt() { return predictedAt; }

    public BigDecimal getWinProbability() { return winProbability; }

    public BigDecimal getPushProbability() { return pushProbability; }

    public BigDecimal getLossProbability() { return lossProbability; }

    public BigDecimal getFairLine() { return fairLine; }

    public BigDecimal getConfidence() { return confidence; }

    public String getExplanation() { return explanation; }

    public Map<String, Object> getMetadata() { return metadata; }

}
