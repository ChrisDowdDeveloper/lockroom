package com.lockroom.api.picks.internal.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Raw internal scores only; the service applies eligibility and reveal rules. */
@Repository
public class PickScoreQueries {
    private final JdbcTemplate jdbc;

    public PickScoreQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<WeeklyScore> weekly(UUID groupSeasonId, UUID weekId) {
        return jdbc.query("""
            SELECT user_id, points, graded_nonvoid_count, wins, losses,
                   pushes, voids, lock_wins, pending_count
              FROM v_group_week_score
             WHERE group_season_id = ? AND week_id = ?
            """, (rs, row) -> new WeeklyScore(
                rs.getObject("user_id", UUID.class), rs.getLong("points"),
                rs.getLong("graded_nonvoid_count"), rs.getLong("wins"),
                rs.getLong("losses"), rs.getLong("pushes"), rs.getLong("voids"),
                rs.getLong("lock_wins"), rs.getLong("pending_count")),
            groupSeasonId, weekId);
    }

    public List<SeasonScore> season(UUID groupSeasonId) {
        return jdbc.query("""
            SELECT user_id, game_points, future_points, total_points, game_wins, lock_wins
              FROM v_group_season_score WHERE group_season_id = ?
            """, (rs, row) -> new SeasonScore(
                rs.getObject("user_id", UUID.class), rs.getLong("game_points"),
                rs.getLong("future_points"), rs.getLong("total_points"),
                rs.getLong("game_wins"), rs.getLong("lock_wins")), groupSeasonId);
    }

    public record WeeklyScore(UUID userId, long points, long gradedNonvoidCount,
        long wins, long losses, long pushes, long voids, long lockWins, long pendingCount) {}

    public record SeasonScore(UUID userId, long gamePoints, long futurePoints, long totalPoints,
        long gameWins, long lockWins) {}
}
