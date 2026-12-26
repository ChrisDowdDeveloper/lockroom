package com.lockroom.api.odds.internal.provider.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** One sportsbook's markets for one game. The key is the provider's book id; the title is never trusted. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BookmakerResponse(
        String key,
        String title,
        @JsonProperty("last_update") Instant lastUpdate,      // fallback timestamp for markets
        List<MarketResponse> markets) {
}
