package com.lockroom.api.insights.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class InsightWeekQuotaId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID userId;
    public UUID weekId;

    public InsightWeekQuotaId() {}

    public InsightWeekQuotaId(UUID userId, UUID weekId) {
        this.userId = userId;
        this.weekId = weekId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof InsightWeekQuotaId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(weekId, that.weekId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, weekId);
    }
}
