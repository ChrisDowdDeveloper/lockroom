package com.lockroom.api.football.internal.provider;

import java.time.Instant;
import java.util.List;

public interface NflDataProvider {
    String namespace();
    List<TeamReference> teams();
    WeekSnapshot week(int season, Phase phase, int week);
    List<InjurySuggestion> injuries();
    
    enum Phase { REGULAR, POSTSEASON }
    enum GameStatus { SCHEDULED, POSTPONED, IN_PROGRESS, FINAL, CANCELLED }
    record TeamReference(String id, String code, String name) {}
    record GameFact(String id, String homeId, String awayId, Instant kickoff,
                    GameStatus status, Integer homeScore, Integer awayScore) {}
    record WeekSnapshot(int season, Phase phase, int week, List<GameFact> games) {
        public WeekSnapshot { games = List.copyOf(games); }
    }

    record InjurySuggestion(String teamId, String athleteId, String name,
                            String status, Instant reportedAt) {}

}
