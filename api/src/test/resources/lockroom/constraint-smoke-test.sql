-- Run with psql -v ON_ERROR_STOP=1 against a disposable local dev database.
-- Never use a production database. No fixture rows survive a successful run.
BEGIN;
DO $test$
DECLARE
    tag text := replace(gen_random_uuid()::text, '-', '');
    u uuid;
    other_u uuid;
    s uuid;
    other_s uuid;
    w uuid;
    t1 uuid;
    t2 uuid;
    g1 uuid;
    g2 uuid;
    g3 uuid;
    fg uuid;
    gs uuid;
    p1 uuid;
    m uuid;
    o1 uuid;
    o2 uuid;
    b1 uuid;
    b2 uuid;
    q1 uuid;
    n uuid;
    actual bigint;
    actual2 bigint;
    actual3 bigint;
    violated text;
    test_year integer;
BEGIN
    SELECT candidate INTO test_year
    FROM generate_series(2100, 2998) AS years(candidate)
    WHERE NOT EXISTS (
        SELECT 1 FROM season
        WHERE year IN (candidate, candidate + 1)
    )
    LIMIT 1;
    IF test_year IS NULL THEN
        RAISE EXCEPTION 'No unused adjacent years available for smoke fixtures';
    END IF;
    INSERT INTO app_user (auth_issuer, auth_subject, username, display_name)
    VALUES ('smoke-test', tag || '-a', 'smoke_' || tag, 'Smoke A')
    RETURNING id INTO u;
    INSERT INTO app_user (auth_issuer, auth_subject, username, display_name)
    VALUES ('smoke-test', tag || '-b', 'other_' || tag, 'Smoke B')
    RETURNING id INTO other_u;
    BEGIN
        INSERT INTO app_user (auth_issuer, auth_subject, username, display_name)
        VALUES ('smoke-test', tag || '-c', upper('smoke_' || tag), 'Smoke C');
        RAISE EXCEPTION 'Expected case-insensitive username uniqueness';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_app_user_username_lower' THEN RAISE; END IF;
    END;

    INSERT INTO season (year, regular_start_at, status)
    VALUES (test_year, now(), 'ACTIVE') RETURNING id INTO s;
    INSERT INTO season (year, regular_start_at, status)
    VALUES (test_year + 1, now(), 'ACTIVE') RETURNING id INTO other_s;
    INSERT INTO week (season_id, phase, week_number, sequence, starts_at, ends_at,
                      schedule_complete, schedule_revision, status)
    VALUES (s, 'REGULAR', 1, 1, now(), now() + interval '7 days', true, 1, 'ACTIVE')
    RETURNING id INTO w;
    INSERT INTO team (code, name, provider_keys, active)
    VALUES ('A' || tag, 'Smoke Team A', '{}', true) RETURNING id INTO t1;
    INSERT INTO team (code, name, provider_keys, active)
    VALUES ('B' || tag, 'Smoke Team B', '{}', true) RETURNING id INTO t2;
    INSERT INTO season_team (season_id, team_id) VALUES (s, t1), (s, t2);
    INSERT INTO game (season_id, week_id, home_team_id, away_team_id, kickoff_at,
                      status, schedule_revision, provider_keys, stats_complete)
    VALUES (s, w, t1, t2, now() + interval '1 day', 'SCHEDULED', 1, '{}', false)
    RETURNING id INTO g1;
    INSERT INTO game (season_id, week_id, home_team_id, away_team_id, kickoff_at,
                      status, schedule_revision, provider_keys, stats_complete)
    VALUES (s, w, t2, t1, now() + interval '2 days', 'SCHEDULED', 1, '{}', false)
    RETURNING id INTO g2;
    INSERT INTO game (season_id, week_id, home_team_id, away_team_id, kickoff_at,
                      status, schedule_revision, provider_keys, stats_complete)
    VALUES (s, w, t1, t2, now() + interval '3 days', 'SCHEDULED', 1, '{}', false)
    RETURNING id INTO g3;

    BEGIN
        INSERT INTO game_result_revision (game_id, revision, status, source_fingerprint, recorded_at)
        VALUES (g1, 1, 'FINAL', tag, now());
        RAISE EXCEPTION 'Expected final result score check';
    EXCEPTION WHEN check_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'ck_game_result_revision_final_scores' THEN RAISE; END IF;
    END;

    INSERT INTO friend_group (name, owner_user_id, created_at)
    VALUES ('Smoke Group ' || tag, u, now()) RETURNING id INTO fg;
    INSERT INTO group_member (group_id, user_id, role, status, joined_at)
    VALUES (fg, u, 'ADMIN', 'ACTIVE', now()), (fg, other_u, 'MEMBER', 'ACTIVE', now());
    INSERT INTO group_season (group_id, season_id, start_week_id, status, created_at)
    VALUES (fg, s, w, 'DRAFT', now()) RETURNING id INTO gs;
    BEGIN
        INSERT INTO group_season (group_id, season_id, start_week_id, status, created_at)
        VALUES (fg, other_s, w, 'DRAFT', now());
        RAISE EXCEPTION 'Expected cross-season week rejection';
    EXCEPTION WHEN foreign_key_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'fk_group_season_week' THEN RAISE; END IF;
    END;
    INSERT INTO group_scoring_rule (group_season_id) VALUES (gs);
    BEGIN
        UPDATE group_scoring_rule SET lock_win = 1001 WHERE group_season_id = gs;
        RAISE EXCEPTION 'Expected scoring bounds';
    EXCEPTION WHEN check_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'ck_group_scoring_bounds' THEN RAISE; END IF;
    END;
    INSERT INTO group_season_member
        (group_season_id, group_id, user_id, enrolled_at, status, status_changed_at)
    VALUES (gs, fg, u, now(), 'ACTIVE', now()),
           (gs, fg, other_u, now(), 'ACTIVE', now());

    INSERT INTO market (season_id, game_id, kind, period, rules_key, contract_key, status, created_at)
    VALUES (s, g1, 'MONEYLINE', 'GAME', 'smoke', tag, 'OPEN', now())
    RETURNING id INTO m;
    INSERT INTO market_outcome (market_id, side_code, outcome_key, label)
    VALUES (m, 'HOME', 'HOME', 'Home') RETURNING id INTO o1;
    INSERT INTO market_outcome (market_id, side_code, outcome_key, label)
    VALUES (m, 'AWAY', 'AWAY', 'Away') RETURNING id INTO o2;
    INSERT INTO sportsbook (code, name, provider_keys, active)
    VALUES ('A' || tag, 'Smoke Book A', '{}', true) RETURNING id INTO b1;
    INSERT INTO sportsbook (code, name, provider_keys, active)
    VALUES ('B' || tag, 'Smoke Book B', '{}', true) RETURNING id INTO b2;
    INSERT INTO odds_quote (sportsbook_id, outcome_id, line, american_price,
                            status, source_key, observed_at, received_at)
    VALUES (b1, o1, NULL, -110, 'ACTIVE', tag, now(), now());
    BEGIN
        INSERT INTO odds_quote (sportsbook_id, outcome_id, line, american_price,
                                status, source_key, observed_at, received_at)
        VALUES (b1, o1, NULL, 120, 'ACTIVE', tag || '-dup', now(), now());
        RAISE EXCEPTION 'Expected nullable quote uniqueness';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_odds_quote_contract' THEN RAISE; END IF;
    END;
    INSERT INTO user_sportsbook_preference (user_id, sportsbook_id, is_primary, created_at)
    VALUES (u, b1, true, now());
    BEGIN
        INSERT INTO user_sportsbook_preference (user_id, sportsbook_id, is_primary, created_at)
        VALUES (u, b2, true, now());
        RAISE EXCEPTION 'Expected one primary sportsbook';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_user_sportsbook_primary' THEN RAISE; END IF;
    END;
    BEGIN
        INSERT INTO model_prediction (market_id, outcome_id, model_version, run_key,
            input_fingerprint, input_data_as_of, predicted_at, win_probability,
            push_probability, loss_probability, metadata)
        VALUES (m, o1, 'test', tag, tag, now(), now(), 0.6, 0.1, 0.4, '{}');
        RAISE EXCEPTION 'Expected probability sum rejection';
    EXCEPTION WHEN check_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'ck_model_prediction_probability_sum' THEN RAISE; END IF;
    END;

    INSERT INTO competition_pick (group_season_id, user_id, season_id, week_id, game_id,
        selected_team_id, is_lock, status, submitted_at, updated_at)
    VALUES (gs, u, s, w, g1, t1, true, 'PENDING', now(), now()) RETURNING id INTO p1;
    BEGIN
        INSERT INTO competition_pick (group_season_id, user_id, season_id, week_id, game_id,
            selected_team_id, is_lock, status, submitted_at, updated_at)
        VALUES (gs, u, s, w, g1, t2, false, 'PENDING', now(), now());
        RAISE EXCEPTION 'Expected duplicate pick rejection';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_competition_pick_game' THEN RAISE; END IF;
    END;
    BEGIN
        INSERT INTO competition_pick (group_season_id, user_id, season_id, week_id, game_id,
            selected_team_id, is_lock, status, submitted_at, updated_at)
        VALUES (gs, u, s, w, g2, t2, true, 'PENDING', now(), now());
        RAISE EXCEPTION 'Expected duplicate weekly lock rejection';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_pick_weekly_lock' THEN RAISE; END IF;
    END;
    BEGIN
        UPDATE competition_pick SET status = 'WON' WHERE id = p1;
        RAISE EXCEPTION 'Expected complete grade requirement';
    EXCEPTION WHEN check_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'ck_pick_grade' THEN RAISE; END IF;
    END;
    UPDATE competition_pick SET status = 'WON', points_awarded = 2,
        graded_at = now(), result_revision = 1 WHERE id = p1;
    INSERT INTO competition_pick (group_season_id, user_id, season_id, week_id, game_id,
        selected_team_id, is_lock, status, points_awarded, graded_at, result_revision,
        submitted_at, updated_at)
    VALUES (gs, u, s, w, g2, t2, false, 'WON', 1, now(), 1, now(), now());
    INSERT INTO super_bowl_pick (group_season_id, user_id, season_id, selected_team_id,
        status, points_awarded, graded_at, result_revision, submitted_at, updated_at)
    VALUES (gs, u, s, t1, 'WON', 3, now(), 1, now(), now());
    SELECT game_points, future_points, total_points INTO actual, actual2, actual3
    FROM v_group_season_score WHERE group_season_id = gs AND user_id = u;
    IF actual IS DISTINCT FROM 3 OR actual2 IS DISTINCT FROM 3 OR actual3 IS DISTINCT FROM 6 THEN
        RAISE EXCEPTION 'Unexpected season score: %, %, %', actual, actual2, actual3;
    END IF;
    SELECT points, wins, lock_wins INTO actual, actual2, actual3
    FROM v_group_week_score WHERE group_season_id = gs AND user_id = u AND week_id = w;
    IF actual IS DISTINCT FROM 3 OR actual2 IS DISTINCT FROM 2 OR actual3 IS DISTINCT FROM 1 THEN
        RAISE EXCEPTION 'Unexpected weekly score: %, %, %', actual, actual2, actual3;
    END IF;

    BEGIN
        INSERT INTO challenge (group_season_id, challenger_user_id, opponent_user_id,
            game_id, market_id, challenger_outcome_id, opponent_outcome_id, sportsbook_id,
            challenger_price, opponent_price, quoted_at, challenger_quote_observed_at,
            opponent_quote_observed_at, contract_snapshot, rules_version, expires_at,
            status, created_at)
        VALUES (gs, u, u, g1, m, o1, o2, b1, -110, 110, now(), now(), now(),
                '{}', 'test', now() + interval '1 day', 'PENDING', now());
        RAISE EXCEPTION 'Expected distinct challenger and opponent';
    EXCEPTION WHEN check_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'ck_challenge_distinct_users' THEN RAISE; END IF;
    END;

    INSERT INTO week_tiebreak_game (week_id, season_id, game_id, designated_at)
    VALUES (w, s, g3, now());
    BEGIN
        INSERT INTO weekly_tiebreaker (group_season_id, user_id, season_id, week_id,
            game_id, predicted_total, submitted_at, updated_at)
        VALUES (gs, u, s, w, g1, 42, now(), now());
        RAISE EXCEPTION 'Expected wrong tiebreak game rejection';
    EXCEPTION WHEN foreign_key_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'fk_weekly_tiebreaker_designated' THEN RAISE; END IF;
    END;

    INSERT INTO insight_week_quota (user_id, week_id, created_at) VALUES (u, w, now());
    INSERT INTO insight_request (user_id, week_id, season_id, game_id, slot,
                                 idempotency_key, state, requested_at)
    VALUES (u, w, s, g1, 1, tag || '-1', 'RESERVED', now()) RETURNING id INTO q1;
    INSERT INTO insight_request (user_id, week_id, season_id, game_id, slot,
                                 idempotency_key, state, requested_at)
    VALUES (u, w, s, g2, 2, tag || '-2', 'RUNNING', now());
    BEGIN
        INSERT INTO insight_request (user_id, week_id, season_id, game_id, slot,
                                     idempotency_key, state, requested_at)
        VALUES (u, w, s, g3, 3, tag || '-3', 'RESERVED', now());
        RAISE EXCEPTION 'Expected invalid third slot rejection';
    EXCEPTION WHEN check_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'ck_insight_request_slot' THEN RAISE; END IF;
    END;
    BEGIN
        INSERT INTO insight_request (user_id, week_id, season_id, game_id, slot,
                                     idempotency_key, state, requested_at)
        VALUES (u, w, s, g3, 1, tag || '-4', 'RESERVED', now());
        RAISE EXCEPTION 'Expected occupied slot rejection';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_insight_request_slot' THEN RAISE; END IF;
    END;
    UPDATE insight_request SET state = 'FAILED', slot = NULL WHERE id = q1;
    INSERT INTO insight_request (user_id, week_id, season_id, game_id, slot,
                                 idempotency_key, state, requested_at)
    VALUES (u, w, s, g3, 1, tag || '-5', 'RESERVED', now());

    INSERT INTO notification (user_id, kind, dedupe_key, payload, created_at)
    VALUES (u, 'SMOKE', tag, '{}', now()) RETURNING id INTO n;
    INSERT INTO notification_delivery (notification_id, channel, state, attempt_count)
    VALUES (n, 'IN_APP', 'PENDING', 0);
    BEGIN
        INSERT INTO notification_delivery (notification_id, channel, state, attempt_count)
        VALUES (n, 'IN_APP', 'PENDING', 0);
        RAISE EXCEPTION 'Expected in-app dedupe with NULL device';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_notification_delivery' THEN RAISE; END IF;
    END;
    INSERT INTO job_run (job_name, scheduled_for, state, attempt_count, metrics)
    VALUES ('smoke-' || tag, now(), 'RUNNING', 1, '{}');
    BEGIN
        INSERT INTO job_run (job_name, scheduled_for, state, attempt_count, metrics)
        VALUES ('smoke-' || tag, now(), 'RUNNING', 1, '{}');
        RAISE EXCEPTION 'Expected duplicate job run rejection';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS violated = CONSTRAINT_NAME;
        IF violated <> 'uq_job_run_schedule' THEN RAISE; END IF;
    END;
    RAISE NOTICE 'LKR-19 constraint and score-view smoke checks passed.';
END;
$test$;
ROLLBACK;
