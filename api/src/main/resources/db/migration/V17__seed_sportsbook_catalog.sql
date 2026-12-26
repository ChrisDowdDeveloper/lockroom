ALTER TABLE sportsbook ADD CONSTRAINT ck_sportsbook_the_odds_api_key
    CHECK (NOT (provider_keys ? 'the_odds_api') OR
           (jsonb_typeof(provider_keys->'the_odds_api') = 'string' AND
            (provider_keys->>'the_odds_api') ~ '^[a-z0-9_]{1,40}$'));
CREATE UNIQUE INDEX uq_sportsbook_the_odds_api_key ON sportsbook ((provider_keys->>'the_odds_api'))
    WHERE (provider_keys->>'the_odds_api') IS NOT NULL;

-- Idempotent seed: keep this INSERT last (tests re-run it on its own).
INSERT INTO sportsbook (code, name, provider_keys, active) VALUES
                                                               ('DRAFTKINGS', 'DraftKings', '{"the_odds_api": "draftkings"}', true),
                                                               ('FANDUEL',    'FanDuel',    '{"the_odds_api": "fanduel"}',    true),
                                                               ('BETMGM',     'BetMGM',     '{"the_odds_api": "betmgm"}',     true),
                                                               ('BETRIVERS',  'BetRivers',  '{"the_odds_api": "betrivers"}',  true)
    ON CONFLICT (code) DO UPDATE
                              SET name = EXCLUDED.name,
                              provider_keys = sportsbook.provider_keys || EXCLUDED.provider_keys;
