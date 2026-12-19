package com.lockroom.api.insights.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "insight_week_quota")
@IdClass(InsightWeekQuotaId.class)
public class InsightWeekQuota {
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Id
    @Column(name = "week_id", nullable = false, updatable = false)
    private UUID weekId;

    @Column(name = "allowance", nullable = false)
    private Integer allowance = 2;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected InsightWeekQuota() {}

    public InsightWeekQuota(UUID userId,
            UUID weekId,
            Instant createdAt) {
        this.userId = userId;
        this.weekId = weekId;
        this.createdAt = createdAt;
    }

    public UUID getUserId() { return userId; }

    public UUID getWeekId() { return weekId; }

    public Integer getAllowance() { return allowance; }
    public void setAllowance(Integer allowance) { this.allowance = allowance; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

}
