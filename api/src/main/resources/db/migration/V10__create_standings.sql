-- V10: standings (Architecture p. 15)
CREATE TABLE week_tiebreak_game (
    week_id uuid PRIMARY KEY,
    season_id uuid NOT NULL,
    game_id uuid NOT NULL,
    designated_at timestamptz NOT NULL,
    frozen_at timestamptz,
    CONSTRAINT uq_week_tiebreak_game UNIQUE (week_id, game_id),
    CONSTRAINT fk_week_tiebreak_game FOREIGN KEY (game_id, week_id, season_id)
        REFERENCES game (id, week_id, season_id) ON DELETE RESTRICT
);
CREATE INDEX ix_week_tiebreak_game ON week_tiebreak_game (game_id, week_id, season_id);

CREATE TABLE weekly_tiebreaker (
    group_season_id uuid NOT NULL,
    user_id uuid NOT NULL,
    season_id uuid NOT NULL,
    week_id uuid NOT NULL,
    game_id uuid NOT NULL,
    predicted_total integer NOT NULL,
    submitted_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT pk_weekly_tiebreaker PRIMARY KEY (group_season_id, user_id, week_id),
    CONSTRAINT fk_weekly_tiebreaker_member FOREIGN KEY (group_season_id, user_id)
        REFERENCES group_season_member (group_season_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_weekly_tiebreaker_group_season FOREIGN KEY (group_season_id, season_id)
        REFERENCES group_season (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_weekly_tiebreaker_designated FOREIGN KEY (week_id, game_id)
        REFERENCES week_tiebreak_game (week_id, game_id) ON DELETE RESTRICT,
    CONSTRAINT fk_weekly_tiebreaker_game FOREIGN KEY (game_id, week_id, season_id)
        REFERENCES game (id, week_id, season_id) ON DELETE RESTRICT,
    CONSTRAINT ck_weekly_tiebreaker_total CHECK (predicted_total >= 0)
);
CREATE INDEX ix_weekly_tiebreaker_group_season
    ON weekly_tiebreaker (group_season_id, season_id);
CREATE INDEX ix_weekly_tiebreaker_designated ON weekly_tiebreaker (week_id, game_id);
CREATE INDEX ix_weekly_tiebreaker_game ON weekly_tiebreaker (game_id, week_id, season_id);

CREATE TABLE group_week_result (
    group_season_id uuid NOT NULL,
    season_id uuid NOT NULL,
    week_id uuid NOT NULL,
    award_revision bigint NOT NULL,
    status text NOT NULL,
    input_fingerprint text NOT NULL,
    finalized_at timestamptz,
    updated_at timestamptz NOT NULL,
    CONSTRAINT pk_group_week_result PRIMARY KEY (group_season_id, week_id),
    CONSTRAINT fk_group_week_result_group_season FOREIGN KEY (group_season_id, season_id)
        REFERENCES group_season (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_group_week_result_week FOREIGN KEY (week_id, season_id)
        REFERENCES week (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT ck_group_week_result_status CHECK (status IN ('WAITING', 'FINAL')),
    CONSTRAINT ck_group_week_result_revision CHECK (award_revision >= 0),
    CONSTRAINT ck_group_week_result_final CHECK (status <> 'FINAL' OR finalized_at IS NOT NULL)
);
CREATE INDEX ix_group_week_result_group_season ON group_week_result (group_season_id, season_id);
CREATE INDEX ix_group_week_result_week ON group_week_result (week_id, season_id);

CREATE TABLE group_week_award (
    group_season_id uuid NOT NULL,
    week_id uuid NOT NULL,
    award_revision bigint NOT NULL,
    user_id uuid NOT NULL,
    points integer NOT NULL,
    tiebreak_error integer,
    awarded_at timestamptz NOT NULL,
    CONSTRAINT pk_group_week_award PRIMARY KEY (group_season_id, week_id, award_revision, user_id),
    CONSTRAINT fk_group_week_award_result FOREIGN KEY (group_season_id, week_id)
        REFERENCES group_week_result (group_season_id, week_id) ON DELETE RESTRICT,
    CONSTRAINT fk_group_week_award_member FOREIGN KEY (group_season_id, user_id)
        REFERENCES group_season_member (group_season_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT ck_group_week_award_revision CHECK (award_revision > 0),
    CONSTRAINT ck_group_week_award_error CHECK (tiebreak_error IS NULL OR tiebreak_error >= 0)
);
CREATE INDEX ix_group_week_award_member ON group_week_award (group_season_id, user_id);
