package com.lockroom.api.odds.internal.provider.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** One NFL game as The Odds API returns it. Transport only: never an entity or an API response. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OddsEventResponse(
        String id,                                            // opaque provider event id
        @JsonProperty("sport_key") String sportKey,           // must be americanfootball_nfl
        @JsonProperty("sport_title") String sportTitle,       // optional, descriptive only
        @JsonProperty("commence_time") Instant commenceTime,  // UTC kickoff
        @JsonProperty("home_team") String homeTeam,           // provider team name
        @JsonProperty("away_team") String awayTeam,           // provider team name
        List<BookmakerResponse> bookmakers) {                 // [] is valid, missing is not
}
