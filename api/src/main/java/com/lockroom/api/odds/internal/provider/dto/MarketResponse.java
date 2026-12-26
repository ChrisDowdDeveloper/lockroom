package com.lockroom.api.odds.internal.provider.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** One market (h2h, spreads or totals) from one book. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MarketResponse(
        String key,
        @JsonProperty("last_update") Instant lastUpdate,      // nullable; preferred when present
        List<OutcomeResponse> outcomes) {

    /** The market's own timestamp, otherwise the bookmaker's. Null if neither was supplied. */
    public Instant observedAt(BookmakerResponse book) {
        return lastUpdate != null ? lastUpdate : book.lastUpdate();
    }
}
