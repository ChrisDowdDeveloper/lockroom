-- V6: odds (Architecture p. 13)
CREATE TABLE sportsbook (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code text NOT NULL,
    name text NOT NULL,
    provider_keys jsonb NOT NULL,
    active boolean NOT NULL,
    CONSTRAINT uq_sportsbook_code UNIQUE (code),
    CONSTRAINT ck_sportsbook_provider_keys CHECK (jsonb_typeof(provider_keys) = 'object')
);

CREATE TABLE odds_quote (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    sportsbook_id uuid NOT NULL,
    outcome_id uuid NOT NULL,
    line numeric(12,4),
    american_price integer NOT NULL,
    status text NOT NULL,
    source_key text NOT NULL,
    observed_at timestamptz NOT NULL,
    received_at timestamptz NOT NULL,
    expires_at timestamptz,
    CONSTRAINT uq_odds_quote_contract UNIQUE NULLS NOT DISTINCT
        (sportsbook_id, outcome_id, line),
    CONSTRAINT fk_odds_quote_book FOREIGN KEY (sportsbook_id)
        REFERENCES sportsbook (id) ON DELETE RESTRICT,
    CONSTRAINT fk_odds_quote_outcome FOREIGN KEY (outcome_id)
        REFERENCES market_outcome (id) ON DELETE RESTRICT,
    CONSTRAINT ck_odds_quote_price CHECK (american_price <= -100 OR american_price >= 100),
    CONSTRAINT ck_odds_quote_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'STALE'))
);
CREATE INDEX ix_odds_quote_outcome_line_observed
    ON odds_quote (outcome_id, line, observed_at DESC);

CREATE TABLE user_sportsbook_preference (
    user_id uuid NOT NULL,
    sportsbook_id uuid NOT NULL,
    is_primary boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL,
    CONSTRAINT pk_user_sportsbook_preference PRIMARY KEY (user_id, sportsbook_id),
    CONSTRAINT fk_user_sportsbook_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT,
    CONSTRAINT fk_user_sportsbook_book FOREIGN KEY (sportsbook_id)
        REFERENCES sportsbook (id) ON DELETE RESTRICT
);
CREATE INDEX ix_user_sportsbook_book ON user_sportsbook_preference (sportsbook_id);
CREATE UNIQUE INDEX uq_user_sportsbook_primary
    ON user_sportsbook_preference (user_id) WHERE is_primary;
