package com.lockroom.api.insights.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "game_analysis")
public class GameAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "input_fingerprint", nullable = false, columnDefinition = "text")
    private String inputFingerprint;

    @Column(name = "report_version", nullable = false, columnDefinition = "text")
    private String reportVersion;

    @Column(name = "model_run_key", nullable = false, columnDefinition = "text")
    private String modelRunKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "report", nullable = true, columnDefinition = "jsonb")
    private Map<String, Object> report;

    @Column(name = "generated_at", nullable = true, columnDefinition = "timestamptz")
    private Instant generatedAt;

    @Column(name = "build_token", nullable = true)
    private UUID buildToken;

    @Column(name = "build_lease_until", nullable = true, columnDefinition = "timestamptz")
    private Instant buildLeaseUntil;

    @Column(name = "failure_code", nullable = true, columnDefinition = "text")
    private String failureCode;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected GameAnalysis() {}

    public GameAnalysis(UUID gameId,
            String inputFingerprint,
            String reportVersion,
            String modelRunKey,
            Status status,
            Instant createdAt) {
        this.gameId = gameId;
        this.inputFingerprint = inputFingerprint;
        this.reportVersion = reportVersion;
        this.modelRunKey = modelRunKey;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }

    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public String getInputFingerprint() { return inputFingerprint; }
    public void setInputFingerprint(String inputFingerprint) { this.inputFingerprint = inputFingerprint; }

    public String getReportVersion() { return reportVersion; }
    public void setReportVersion(String reportVersion) { this.reportVersion = reportVersion; }

    public String getModelRunKey() { return modelRunKey; }
    public void setModelRunKey(String modelRunKey) { this.modelRunKey = modelRunKey; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Map<String, Object> getReport() { return report; }
    public void setReport(Map<String, Object> report) { this.report = report; }

    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }

    public UUID getBuildToken() { return buildToken; }
    public void setBuildToken(UUID buildToken) { this.buildToken = buildToken; }

    public Instant getBuildLeaseUntil() { return buildLeaseUntil; }
    public void setBuildLeaseUntil(Instant buildLeaseUntil) { this.buildLeaseUntil = buildLeaseUntil; }

    public String getFailureCode() { return failureCode; }
    public void setFailureCode(String failureCode) { this.failureCode = failureCode; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public enum Status {
        BUILDING, READY, FAILED
    }

}
