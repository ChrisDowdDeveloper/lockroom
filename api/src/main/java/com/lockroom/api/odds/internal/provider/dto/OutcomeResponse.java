package com.lockroom.api.odds.internal.provider.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * One side of a market. price is a wrapper so a missing value stays null instead of 0.
 * point is exact (no binary floating point) and null for moneyline.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OutcomeResponse(
        String name,          // team name, or Over / Under
        Integer price,        // American odds, e.g. -110 or 195
        BigDecimal point) {   // spread or total, e.g. -3.5 or 47.5
}
