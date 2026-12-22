-- LKR-57: ESPN identity namespace. V1–V15 remain immutable.
-- Fail the migration if existing data is malformed or ambiguous; reconcile it first.

ALTER TABLE team ADD CONSTRAINT ck_team_espn_provider_id
    CHECK (NOT (provider_keys ? 'espn') OR
           (jsonb_typeof(provider_keys->'espn') = 'string' AND
            (provider_keys->>'espn') ~ '^[0-9]{1,20}$'));
CREATE UNIQUE INDEX uq_team_espn_provider_id ON team ((provider_keys->>'espn'))
    WHERE (provider_keys->>'espn') IS NOT NULL;

ALTER TABLE game ADD CONSTRAINT ck_game_espn_provider_id
    CHECK (NOT (provider_keys ? 'espn') OR
           (jsonb_typeof(provider_keys->'espn') = 'string' AND
            (provider_keys->>'espn') ~ '^[0-9]{1,20}$'));
CREATE UNIQUE INDEX uq_game_espn_provider_id ON game ((provider_keys->>'espn'))
    WHERE (provider_keys->>'espn') IS NOT NULL;

ALTER TABLE player ADD CONSTRAINT ck_player_espn_provider_id
    CHECK (NOT (provider_keys ? 'espn') OR
           (jsonb_typeof(provider_keys->'espn') = 'string' AND
            (provider_keys->>'espn') ~ '^[0-9]{1,20}$'));
CREATE UNIQUE INDEX uq_player_espn_provider_id ON player ((provider_keys->>'espn'))
    WHERE (provider_keys->>'espn') IS NOT NULL;
