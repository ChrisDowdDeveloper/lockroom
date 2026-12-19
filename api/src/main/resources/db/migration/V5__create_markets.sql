-- V5: markets (Architecture p. 12)
CREATE TABLE market (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    season_id uuid NOT NULL,
    game_id uuid,
    player_id uuid,
    team_id uuid,
    kind text NOT NULL,
    stat_code text,
    period text NOT NULL,
    rules_key text NOT NULL,
    contract_key text NOT NULL,
    status text NOT NULL,
    result_revision bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_market_contract UNIQUE (contract_key),
    CONSTRAINT fk_market_season FOREIGN KEY (season_id)
        REFERENCES season (id) ON DELETE RESTRICT,
    CONSTRAINT fk_market_game FOREIGN KEY (game_id, season_id)
        REFERENCES game (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT fk_market_player FOREIGN KEY (player_id)
        REFERENCES player (id) ON DELETE RESTRICT,
    CONSTRAINT fk_market_team FOREIGN KEY (team_id)
        REFERENCES team (id) ON DELETE RESTRICT,
    CONSTRAINT ck_market_kind CHECK (
        kind IN ('MONEYLINE', 'SPREAD', 'TOTAL', 'PLAYER_PROP', 'FUTURE', 'OTHER')
    ),
    CONSTRAINT ck_market_scope CHECK (
        (kind = 'FUTURE' AND game_id IS NULL)
        OR (kind <> 'FUTURE' AND game_id IS NOT NULL)
    ),
    CONSTRAINT ck_market_player_prop CHECK (
        kind <> 'PLAYER_PROP' OR (player_id IS NOT NULL AND stat_code IS NOT NULL)
    ),
    CONSTRAINT ck_market_status CHECK (status IN ('OPEN', 'LOCKED', 'SETTLED', 'VOID')),
    CONSTRAINT ck_market_revision CHECK (result_revision >= 0)
);
CREATE INDEX ix_market_season ON market (season_id);
CREATE INDEX ix_market_game ON market (game_id, season_id);
CREATE INDEX ix_market_player ON market (player_id);
CREATE INDEX ix_market_team ON market (team_id);

CREATE TABLE market_outcome (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    market_id uuid NOT NULL,
    side_code text NOT NULL,
    team_id uuid,
    player_id uuid,
    outcome_key text NOT NULL,
    label text NOT NULL,
    CONSTRAINT uq_market_outcome_key UNIQUE (market_id, outcome_key),
    CONSTRAINT uq_market_outcome_id_market UNIQUE (id, market_id),
    CONSTRAINT fk_market_outcome_market FOREIGN KEY (market_id)
        REFERENCES market (id) ON DELETE RESTRICT,
    CONSTRAINT fk_market_outcome_team FOREIGN KEY (team_id)
        REFERENCES team (id) ON DELETE RESTRICT,
    CONSTRAINT fk_market_outcome_player FOREIGN KEY (player_id)
        REFERENCES player (id) ON DELETE RESTRICT
);
CREATE INDEX ix_market_outcome_team ON market_outcome (team_id);
CREATE INDEX ix_market_outcome_player ON market_outcome (player_id);

CREATE TABLE market_result_revision (
    market_id uuid NOT NULL,
    revision bigint NOT NULL,
    state text NOT NULL,
    result_value numeric(12,4),
    winning_outcome_id uuid,
    facts jsonb NOT NULL,
    source_fingerprint text NOT NULL,
    rules_version text NOT NULL,
    recorded_at timestamptz NOT NULL,
    CONSTRAINT pk_market_result_revision PRIMARY KEY (market_id, revision),
    CONSTRAINT uq_market_result_source UNIQUE (market_id, source_fingerprint),
    CONSTRAINT fk_market_result_market FOREIGN KEY (market_id)
        REFERENCES market (id) ON DELETE RESTRICT,
    CONSTRAINT fk_market_result_winner FOREIGN KEY (winning_outcome_id, market_id)
        REFERENCES market_outcome (id, market_id) ON DELETE RESTRICT,
    CONSTRAINT ck_market_result_state CHECK (state IN ('SETTLED', 'VOID', 'RETRACTED')),
    CONSTRAINT ck_market_result_revision CHECK (revision > 0)
);
CREATE INDEX ix_market_result_winner
    ON market_result_revision (winning_outcome_id, market_id);
