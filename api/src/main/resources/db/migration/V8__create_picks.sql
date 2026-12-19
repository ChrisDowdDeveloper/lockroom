-- V8: picks (Architecture p. 14)
CREATE TABLE competition_pick (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_season_id uuid NOT NULL,
    user_id uuid NOT NULL,
    season_id uuid NOT NULL,
    week_id uuid NOT NULL,
    game_id uuid NOT NULL,
    selected_team_id uuid NOT NULL,
    is_lock boolean NOT NULL,
    status text NOT NULL,
    points_awarded integer,
    graded_at timestamptz,
    result_revision bigint,
    submitted_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT uq_competition_pick_game UNIQUE (group_season_id, user_id, game_id),
    CONSTRAINT fk_pick_member FOREIGN KEY (group_season_id, user_id)
        REFERENCES group_season_member (group_season_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_pick_group_season FOREIGN KEY (group_season_id, season_id)
        REFERENCES group_season (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_pick_game FOREIGN KEY (game_id, week_id, season_id)
        REFERENCES game (id, week_id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_pick_team FOREIGN KEY (season_id, selected_team_id)
        REFERENCES season_team (season_id, team_id) ON DELETE RESTRICT,
    CONSTRAINT ck_pick_status CHECK (status IN ('PENDING', 'WON', 'LOST', 'PUSH', 'VOID')),
    CONSTRAINT ck_pick_grade CHECK (
        (status = 'PENDING' AND points_awarded IS NULL
            AND graded_at IS NULL AND result_revision IS NULL)
        OR
        (status <> 'PENDING' AND points_awarded IS NOT NULL
            AND graded_at IS NOT NULL AND result_revision IS NOT NULL
            AND result_revision > 0)
    ),
    CONSTRAINT ck_pick_zero_points CHECK (
        status NOT IN ('PUSH', 'VOID') OR points_awarded = 0
    )
);
CREATE UNIQUE INDEX uq_pick_weekly_lock
    ON competition_pick (group_season_id, user_id, week_id)
    WHERE is_lock AND status <> 'VOID';
CREATE INDEX ix_pick_group_season ON competition_pick (group_season_id, season_id);
CREATE INDEX ix_pick_game ON competition_pick (game_id, week_id, season_id);
CREATE INDEX ix_pick_team ON competition_pick (season_id, selected_team_id);
CREATE INDEX ix_pick_group_week_status ON competition_pick (group_season_id, week_id, status);
CREATE INDEX ix_pick_game_status ON competition_pick (game_id, status);

CREATE TABLE super_bowl_pick (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_season_id uuid NOT NULL,
    user_id uuid NOT NULL,
    season_id uuid NOT NULL,
    selected_team_id uuid NOT NULL,
    status text NOT NULL,
    points_awarded integer,
    graded_at timestamptz,
    result_revision bigint,
    submitted_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT uq_super_bowl_pick_member UNIQUE (group_season_id, user_id),
    CONSTRAINT fk_super_bowl_pick_member FOREIGN KEY (group_season_id, user_id)
        REFERENCES group_season_member (group_season_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_super_bowl_pick_group_season FOREIGN KEY (group_season_id, season_id)
        REFERENCES group_season (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_super_bowl_pick_team FOREIGN KEY (season_id, selected_team_id)
        REFERENCES season_team (season_id, team_id) ON DELETE RESTRICT,
    CONSTRAINT ck_super_bowl_pick_status CHECK (status IN ('PENDING', 'WON', 'LOST', 'VOID')),
    CONSTRAINT ck_super_bowl_pick_grade CHECK (
        (status = 'PENDING' AND points_awarded IS NULL
            AND graded_at IS NULL AND result_revision IS NULL)
        OR
        (status <> 'PENDING' AND points_awarded IS NOT NULL
            AND graded_at IS NOT NULL AND result_revision IS NOT NULL
            AND result_revision > 0)
    ),
    CONSTRAINT ck_super_bowl_pick_void CHECK (status <> 'VOID' OR points_awarded = 0)
);
CREATE INDEX ix_super_bowl_pick_group_season
    ON super_bowl_pick (group_season_id, season_id);
CREATE INDEX ix_super_bowl_pick_team ON super_bowl_pick (season_id, selected_team_id);

CREATE TABLE pick_grade_revision (
    pick_id uuid NOT NULL,
    result_revision bigint NOT NULL,
    result text NOT NULL,
    points integer,
    graded_at timestamptz NOT NULL,
    scoring_snapshot jsonb NOT NULL,
    CONSTRAINT pk_pick_grade_revision PRIMARY KEY (pick_id, result_revision),
    CONSTRAINT fk_pick_grade_pick FOREIGN KEY (pick_id)
        REFERENCES competition_pick (id) ON DELETE RESTRICT,
    CONSTRAINT ck_pick_grade_revision_number CHECK (result_revision > 0),
    CONSTRAINT ck_pick_grade_result CHECK (result IN ('WON', 'LOST', 'PUSH', 'VOID', 'PENDING')),
    CONSTRAINT ck_pick_grade_points CHECK ((result = 'PENDING') = (points IS NULL)),
    CONSTRAINT ck_pick_grade_zero CHECK (result NOT IN ('PUSH', 'VOID') OR points = 0)
);

CREATE TABLE super_bowl_grade_revision (
    pick_id uuid NOT NULL,
    result_revision bigint NOT NULL,
    result text NOT NULL,
    points integer,
    graded_at timestamptz NOT NULL,
    scoring_snapshot jsonb NOT NULL,
    CONSTRAINT pk_super_bowl_grade_revision PRIMARY KEY (pick_id, result_revision),
    CONSTRAINT fk_super_bowl_grade_pick FOREIGN KEY (pick_id)
        REFERENCES super_bowl_pick (id) ON DELETE RESTRICT,
    CONSTRAINT ck_super_bowl_grade_revision_number CHECK (result_revision > 0),
    CONSTRAINT ck_super_bowl_grade_result CHECK (result IN ('WON', 'LOST', 'VOID', 'PENDING')),
    CONSTRAINT ck_super_bowl_grade_points CHECK ((result = 'PENDING') = (points IS NULL)),
    CONSTRAINT ck_super_bowl_grade_zero CHECK (result <> 'VOID' OR points = 0)
);
