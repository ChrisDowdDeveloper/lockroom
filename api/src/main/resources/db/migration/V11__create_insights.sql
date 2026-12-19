-- V11: insights (Architecture p. 16)
CREATE TABLE game_analysis (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id uuid NOT NULL,
    input_fingerprint text NOT NULL,
    report_version text NOT NULL,
    model_run_key text NOT NULL,
    status text NOT NULL,
    report jsonb,
    generated_at timestamptz,
    build_token uuid,
    build_lease_until timestamptz,
    failure_code text,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_game_analysis_input UNIQUE (game_id, input_fingerprint, report_version),
    CONSTRAINT fk_game_analysis_game FOREIGN KEY (game_id)
        REFERENCES game (id) ON DELETE RESTRICT,
    CONSTRAINT ck_game_analysis_status CHECK (status IN ('BUILDING', 'READY', 'FAILED')),
    CONSTRAINT ck_game_analysis_ready CHECK (
        status <> 'READY' OR (report IS NOT NULL AND generated_at IS NOT NULL)
    )
);

CREATE TABLE insight_week_quota (
    user_id uuid NOT NULL,
    week_id uuid NOT NULL,
    allowance integer NOT NULL DEFAULT 2,
    created_at timestamptz NOT NULL,
    CONSTRAINT pk_insight_week_quota PRIMARY KEY (user_id, week_id),
    CONSTRAINT fk_insight_quota_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT,
    CONSTRAINT fk_insight_quota_week FOREIGN KEY (week_id)
        REFERENCES week (id) ON DELETE RESTRICT,
    CONSTRAINT ck_insight_quota_allowance CHECK (allowance = 2)
);
CREATE INDEX ix_insight_quota_week ON insight_week_quota (week_id);

CREATE TABLE insight_request (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    week_id uuid NOT NULL,
    season_id uuid NOT NULL,
    game_id uuid NOT NULL,
    analysis_id uuid,
    slot integer,
    idempotency_key text NOT NULL,
    state text NOT NULL,
    requested_at timestamptz NOT NULL,
    completed_at timestamptz,
    lease_until timestamptz,
    failure_code text,
    CONSTRAINT uq_insight_request_key UNIQUE (user_id, idempotency_key),
    CONSTRAINT fk_insight_request_quota FOREIGN KEY (user_id, week_id)
        REFERENCES insight_week_quota (user_id, week_id) ON DELETE RESTRICT,
    CONSTRAINT fk_insight_request_game FOREIGN KEY (game_id, week_id, season_id)
        REFERENCES game (id, week_id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_insight_request_analysis FOREIGN KEY (analysis_id)
        REFERENCES game_analysis (id) ON DELETE RESTRICT,
    CONSTRAINT ck_insight_request_state CHECK (
        state IN ('RESERVED', 'RUNNING', 'COMPLETED', 'FAILED')
    ),
    CONSTRAINT ck_insight_request_slot CHECK (
        (state = 'FAILED' AND slot IS NULL)
        OR (state <> 'FAILED' AND slot IS NOT NULL AND slot BETWEEN 1 AND 2)
    ),
    CONSTRAINT ck_insight_request_completed CHECK (
        state <> 'COMPLETED' OR (analysis_id IS NOT NULL AND completed_at IS NOT NULL)
    )
);
CREATE UNIQUE INDEX uq_insight_request_slot
    ON insight_request (user_id, week_id, slot) WHERE slot IS NOT NULL;
CREATE UNIQUE INDEX uq_insight_request_active_game
    ON insight_request (user_id, week_id, game_id)
    WHERE state IN ('RESERVED', 'RUNNING', 'COMPLETED');
CREATE INDEX ix_insight_request_user_week_state ON insight_request (user_id, week_id, state);
CREATE INDEX ix_insight_request_game ON insight_request (game_id, week_id, season_id);
CREATE INDEX ix_insight_request_analysis ON insight_request (analysis_id);
