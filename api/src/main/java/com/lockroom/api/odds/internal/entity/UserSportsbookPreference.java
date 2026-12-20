package com.lockroom.api.odds.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_sportsbook_preference")
@IdClass(UserSportsbookPreferenceId.class)
public class UserSportsbookPreference {
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Id
    @Column(name = "sportsbook_id", nullable = false, updatable = false)
    private UUID sportsbookId;

    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected UserSportsbookPreference() {}

    public UserSportsbookPreference(UUID userId,
            UUID sportsbookId,
            Instant createdAt) {
        this.userId = userId;
        this.sportsbookId = sportsbookId;
        this.createdAt = createdAt;
    }

    public UUID getUserId() { return userId; }

    public UUID getSportsbookId() { return sportsbookId; }

    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean isPrimary) { this.isPrimary = isPrimary; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

}
