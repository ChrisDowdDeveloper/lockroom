-- V9: challenges (Architecture p. 15)
CREATE TABLE challenge (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_season_id uuid NOT NULL,
    challenger_user_id uuid NOT NULL,
    opponent_user_id uuid NOT NULL,
    game_id uuid NOT NULL,
    market_id uuid NOT NULL,
    challenger_outcome_id uuid NOT NULL,
    opponent_outcome_id uuid NOT NULL,
    sportsbook_id uuid NOT NULL,
    challenger_line numeric(12,4),
    opponent_line numeric(12,4),
    challenger_price integer NOT NULL,
    opponent_price integer NOT NULL,
    quoted_at timestamptz NOT NULL,
    challenger_quote_observed_at timestamptz NOT NULL,
    opponent_quote_observed_at timestamptz NOT NULL,
    contract_snapshot jsonb NOT NULL,
    rules_version text NOT NULL,
    expires_at timestamptz NOT NULL,
    status text NOT NULL,
    accepted_at timestamptz,
    winner_user_id uuid,
    result_revision bigint,
    settled_at timestamptz,
    created_at timestamptz NOT NULL,
    CONSTRAINT fk_challenge_challenger FOREIGN KEY (group_season_id, challenger_user_id)
        REFERENCES group_season_member (group_season_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_opponent FOREIGN KEY (group_season_id, opponent_user_id)
        REFERENCES group_season_member (group_season_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_game FOREIGN KEY (game_id)
        REFERENCES game (id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_market FOREIGN KEY (market_id)
        REFERENCES market (id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_book FOREIGN KEY (sportsbook_id)
        REFERENCES sportsbook (id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_challenger_outcome FOREIGN KEY (challenger_outcome_id, market_id)
        REFERENCES market_outcome (id, market_id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_opponent_outcome FOREIGN KEY (opponent_outcome_id, market_id)
        REFERENCES market_outcome (id, market_id) ON DELETE RESTRICT,
    CONSTRAINT ck_challenge_distinct_users CHECK (challenger_user_id <> opponent_user_id),
    CONSTRAINT ck_challenge_distinct_outcomes CHECK (challenger_outcome_id <> opponent_outcome_id),
    CONSTRAINT ck_challenge_winner CHECK (
        winner_user_id IS NULL OR winner_user_id IN (challenger_user_id, opponent_user_id)
    ),
    CONSTRAINT ck_challenge_prices CHECK (
        (challenger_price <= -100 OR challenger_price >= 100)
        AND (opponent_price <= -100 OR opponent_price >= 100)
    ),
    CONSTRAINT ck_challenge_status CHECK (
        status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'CANCELLED', 'EXPIRED',
                   'SETTLED', 'PUSH', 'VOID')
    ),
    CONSTRAINT ck_challenge_revision CHECK (result_revision IS NULL OR result_revision > 0)
);
CREATE INDEX ix_challenge_challenger ON challenge (group_season_id, challenger_user_id);
CREATE INDEX ix_challenge_opponent ON challenge (group_season_id, opponent_user_id);
CREATE INDEX ix_challenge_game ON challenge (game_id);
CREATE INDEX ix_challenge_market_status ON challenge (market_id, status);
CREATE INDEX ix_challenge_book ON challenge (sportsbook_id);
CREATE INDEX ix_challenge_challenger_outcome ON challenge (challenger_outcome_id, market_id);
CREATE INDEX ix_challenge_opponent_outcome ON challenge (opponent_outcome_id, market_id);

CREATE TABLE challenge_grade_revision (
    challenge_id uuid NOT NULL,
    market_result_revision bigint NOT NULL,
    grade text NOT NULL,
    winner_user_id uuid,
    recorded_at timestamptz NOT NULL,
    grade_facts jsonb NOT NULL,
    CONSTRAINT pk_challenge_grade_revision PRIMARY KEY (challenge_id, market_result_revision),
    CONSTRAINT fk_challenge_grade_challenge FOREIGN KEY (challenge_id)
        REFERENCES challenge (id) ON DELETE RESTRICT,
    CONSTRAINT fk_challenge_grade_winner FOREIGN KEY (winner_user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT,
    CONSTRAINT ck_challenge_grade_revision CHECK (market_result_revision > 0),
    CONSTRAINT ck_challenge_grade CHECK (grade IN ('SETTLED', 'PUSH', 'VOID', 'RETRACTED'))
);
CREATE INDEX ix_challenge_grade_winner ON challenge_grade_revision (winner_user_id);
