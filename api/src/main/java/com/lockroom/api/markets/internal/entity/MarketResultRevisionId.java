package com.lockroom.api.markets.internal.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class MarketResultRevisionId implements Serializable {
    private static final long serialVersionUID = 1L;
    public UUID marketId;
    public Long revision;

    public MarketResultRevisionId() {}

    public MarketResultRevisionId(UUID marketId, Long revision) {
        this.marketId = marketId;
        this.revision = revision;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof MarketResultRevisionId that)) return false;
        return Objects.equals(marketId, that.marketId)
                && Objects.equals(revision, that.revision);
    }

    @Override
    public int hashCode() {
        return Objects.hash(marketId, revision);
    }
}
