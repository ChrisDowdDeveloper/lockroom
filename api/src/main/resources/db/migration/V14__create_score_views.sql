-- V14: score views (Architecture p. 17)
-- These internal projections return only members with picks.
-- Apply roster eligibility and visibility rules in the owning service.

CREATE VIEW v_group_week_score AS
SELECT
    group_season_id,
    user_id,
    week_id,
    sum(coalesce(points_awarded, 0)) AS points,
    count(*) FILTER (WHERE status IN ('WON', 'LOST', 'PUSH')) AS graded_nonvoid_count,
    count(*) FILTER (WHERE status = 'WON') AS wins,
    count(*) FILTER (WHERE status = 'LOST') AS losses,
    count(*) FILTER (WHERE status = 'PUSH') AS pushes,
    count(*) FILTER (WHERE status = 'VOID') AS voids,
    count(*) FILTER (WHERE status = 'WON' AND is_lock) AS lock_wins,
    count(*) FILTER (WHERE status = 'PENDING') AS pending_count
FROM competition_pick
GROUP BY group_season_id, user_id, week_id;

CREATE VIEW v_group_season_score AS
WITH game_totals AS (
    SELECT
        group_season_id,
        user_id,
        sum(coalesce(points_awarded, 0)) AS game_points,
        count(*) FILTER (WHERE status = 'WON') AS game_wins,
        count(*) FILTER (WHERE status = 'WON' AND is_lock) AS lock_wins
    FROM competition_pick
    GROUP BY group_season_id, user_id
),
future_totals AS (
    SELECT
        group_season_id,
        user_id,
        sum(coalesce(points_awarded, 0)) AS future_points
    FROM super_bowl_pick
    GROUP BY group_season_id, user_id
)
SELECT
    coalesce(g.group_season_id, f.group_season_id) AS group_season_id,
    coalesce(g.user_id, f.user_id) AS user_id,
    coalesce(g.game_points, 0) AS game_points,
    coalesce(f.future_points, 0) AS future_points,
    coalesce(g.game_points, 0) + coalesce(f.future_points, 0) AS total_points,
    coalesce(g.game_wins, 0) AS game_wins,
    coalesce(g.lock_wins, 0) AS lock_wins
FROM game_totals g
FULL OUTER JOIN future_totals f
    ON g.group_season_id = f.group_season_id
    AND g.user_id = f.user_id;
