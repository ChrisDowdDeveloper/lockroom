package com.lockroom.api.groups.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "group_invite")
public class GroupInvite {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "group_season_id", nullable = false)
    private UUID groupSeasonId;

    @Column(name = "inviter_user_id", nullable = false)
    private UUID inviterUserId;

    @Column(name = "token_hash", nullable = false, columnDefinition = "text")
    private String tokenHash;

    @Column(name = "expires_at", nullable = false, columnDefinition = "timestamptz")
    private Instant expiresAt;

    @Column(name = "revoked_at", nullable = true, columnDefinition = "timestamptz")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected GroupInvite() {}

    public GroupInvite(UUID groupSeasonId,
            UUID inviterUserId,
            String tokenHash,
            Instant expiresAt,
            Instant createdAt) {
        this.groupSeasonId = groupSeasonId;
        this.inviterUserId = inviterUserId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }

    public UUID getGroupSeasonId() { return groupSeasonId; }
    public void setGroupSeasonId(UUID groupSeasonId) { this.groupSeasonId = groupSeasonId; }

    public UUID getInviterUserId() { return inviterUserId; }
    public void setInviterUserId(UUID inviterUserId) { this.inviterUserId = inviterUserId; }

    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

}
