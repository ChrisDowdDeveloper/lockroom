package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "injury_report")
@Immutable
public class InjuryReport {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = true)
    private UUID gameId;

    @Column(name = "reported_at", nullable = false, columnDefinition = "timestamptz")
    private Instant reportedAt;

    @Column(name = "status", nullable = false, columnDefinition = "text")
    private String status;

    @Column(name = "detail", nullable = true, columnDefinition = "text")
    private String detail;

    @Column(name = "provider_key", nullable = false, columnDefinition = "text")
    private String providerKey;

    @Column(name = "source_revision", nullable = false, columnDefinition = "text")
    private String sourceRevision;

    protected InjuryReport() {}

    public InjuryReport(UUID playerId,
                        UUID gameId,
                        Instant reportedAt,
                        String status,
                        String detail,
                        String providerKey,
                        String sourceRevision) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.reportedAt = reportedAt;
        this.status = status;
        this.detail = detail;
        this.providerKey = providerKey;
        this.sourceRevision = sourceRevision;
    }

    public UUID getId() { return id; }

    public UUID getPlayerId() { return playerId; }

    public UUID getGameId() { return gameId; }

    public Instant getReportedAt() { return reportedAt; }

    public String getStatus() { return status; }

    public String getDetail() { return detail; }

    public String getProviderKey() { return providerKey; }

    public String getSourceRevision() { return sourceRevision; }

}
