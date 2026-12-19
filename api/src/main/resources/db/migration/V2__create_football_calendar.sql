-- =====================================================================
-- V2: Football calendar and identity
-- Owner module: football
-- Source: Lockroom 1.0 Final Architecture, page 11
-- =====================================================================

-- =====================================================================
-- SEASON
-- =====================================================================

CREATE TABLE season (
                        id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                        year                  integer NOT NULL,
                        regular_start_at      timestamptz NOT NULL,
                        status                text NOT NULL,
                        champion_team_id      uuid,
                        champion_revision     bigint NOT NULL DEFAULT 0,
                        champion_finalized_at timestamptz,

                        CONSTRAINT uq_season_year
                            UNIQUE (year),

                        CONSTRAINT ck_season_status
                            CHECK (status IN ('UPCOMING', 'ACTIVE', 'FINAL')),

                        CONSTRAINT ck_season_champion_revision
                            CHECK (champion_revision >= 0),

                        CONSTRAINT ck_season_champion_finalized
                            CHECK (
                                (champion_team_id IS NULL)
                                    =
                                (champion_finalized_at IS NULL)
                                )
);

-- =====================================================================
-- WEEK
-- =====================================================================

CREATE TABLE week (
                      id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                      season_id         uuid NOT NULL,
                      phase             text NOT NULL,
                      week_number       integer NOT NULL,
                      sequence          integer NOT NULL,
                      starts_at         timestamptz NOT NULL,
                      ends_at           timestamptz NOT NULL,
                      schedule_complete boolean NOT NULL,
                      schedule_revision bigint NOT NULL,
                      status            text NOT NULL,

                      CONSTRAINT fk_week_season
                          FOREIGN KEY (season_id)
                              REFERENCES season (id) ON DELETE RESTRICT,

                      CONSTRAINT uq_week_phase_number
                          UNIQUE (season_id, phase, week_number),

                      CONSTRAINT uq_week_sequence
                          UNIQUE (season_id, sequence),

                      CONSTRAINT uq_week_id_season
                          UNIQUE (id, season_id),

                      CONSTRAINT ck_week_phase
                          CHECK (phase IN ('REGULAR', 'POSTSEASON')),

                      CONSTRAINT ck_week_number
                          CHECK (week_number > 0),

                      CONSTRAINT ck_week_sequence
                          CHECK (sequence > 0),

                      CONSTRAINT ck_week_dates
                          CHECK (ends_at > starts_at),

                      CONSTRAINT ck_week_schedule_revision
                          CHECK (schedule_revision >= 0),

                      CONSTRAINT ck_week_status
                          CHECK (status IN ('UPCOMING', 'ACTIVE', 'FINAL'))
);

-- =====================================================================
-- TEAM
-- =====================================================================

CREATE TABLE team (
                      id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                      code          text NOT NULL,
                      name          text NOT NULL,
                      provider_keys jsonb NOT NULL,
                      active        boolean NOT NULL,

                      CONSTRAINT uq_team_code
                          UNIQUE (code),

                      CONSTRAINT ck_team_provider_keys
                          CHECK (jsonb_typeof(provider_keys) = 'object')
);

-- =====================================================================
-- SEASON TEAM
-- =====================================================================

CREATE TABLE season_team (
                             season_id uuid NOT NULL,
                             team_id   uuid NOT NULL,

                             CONSTRAINT pk_season_team
                                 PRIMARY KEY (season_id, team_id),

                             CONSTRAINT fk_season_team_season
                                 FOREIGN KEY (season_id)
                                     REFERENCES season (id) ON DELETE RESTRICT,

                             CONSTRAINT fk_season_team_team
                                 FOREIGN KEY (team_id)
                                     REFERENCES team (id) ON DELETE RESTRICT
);

CREATE INDEX ix_season_team_team
    ON season_team (team_id);

-- Resolve the circular relationship after both tables exist.
ALTER TABLE season
    ADD CONSTRAINT fk_season_champion
        FOREIGN KEY (id, champion_team_id)
            REFERENCES season_team (season_id, team_id)
            ON DELETE RESTRICT;

-- =====================================================================
-- PLAYER
-- =====================================================================

CREATE TABLE player (
                        id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                        current_team_id uuid,
                        full_name       text NOT NULL,
                        position        text,
                        provider_keys   jsonb NOT NULL,
                        active          boolean NOT NULL,

                        CONSTRAINT fk_player_current_team
                            FOREIGN KEY (current_team_id)
                                REFERENCES team (id) ON DELETE RESTRICT,

                        CONSTRAINT ck_player_provider_keys
                            CHECK (jsonb_typeof(provider_keys) = 'object')
);

CREATE INDEX ix_player_current_team
    ON player (current_team_id);

-- =====================================================================
-- GAME
-- =====================================================================

CREATE TABLE game (
                      id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                      season_id         uuid NOT NULL,
                      week_id           uuid NOT NULL,
                      home_team_id      uuid NOT NULL,
                      away_team_id      uuid NOT NULL,
                      kickoff_at        timestamptz NOT NULL,
                      status            text NOT NULL,
                      schedule_revision bigint NOT NULL,
                      result_revision   bigint NOT NULL DEFAULT 0,
                      revealed_at       timestamptz,
                      provider_keys     jsonb NOT NULL,
                      home_score        integer,
                      away_score        integer,
                      stats_complete    boolean NOT NULL,
                      stats_revision    bigint NOT NULL DEFAULT 0,

                      CONSTRAINT uq_game_week_season
                          UNIQUE (id, week_id, season_id),

                      CONSTRAINT uq_game_season
                          UNIQUE (id, season_id),

                      CONSTRAINT fk_game_week
                          FOREIGN KEY (week_id, season_id)
                              REFERENCES week (id, season_id)
                              ON DELETE RESTRICT,

                      CONSTRAINT fk_game_home_team
                          FOREIGN KEY (season_id, home_team_id)
                              REFERENCES season_team (season_id, team_id)
                              ON DELETE RESTRICT,

                      CONSTRAINT fk_game_away_team
                          FOREIGN KEY (season_id, away_team_id)
                              REFERENCES season_team (season_id, team_id)
                              ON DELETE RESTRICT,

                      CONSTRAINT ck_game_distinct_teams
                          CHECK (home_team_id <> away_team_id),

                      CONSTRAINT ck_game_status
                          CHECK (
                              status IN (
                                         'SCHEDULED',
                                         'POSTPONED',
                                         'IN_PROGRESS',
                                         'FINAL',
                                         'CANCELLED'
                                  )
                              ),

                      CONSTRAINT ck_game_scores
                          CHECK (
                              (home_score IS NULL OR home_score >= 0)
                                  AND
                              (away_score IS NULL OR away_score >= 0)
                              ),

                      CONSTRAINT ck_game_final_scores
                          CHECK (
                              status <> 'FINAL'
                                  OR (
                                  home_score IS NOT NULL
                                      AND away_score IS NOT NULL
                                  )
                              ),

                      CONSTRAINT ck_game_revisions
                          CHECK (
                              schedule_revision >= 0
                                  AND result_revision >= 0
                                  AND stats_revision >= 0
                              ),

                      CONSTRAINT ck_game_provider_keys
                          CHECK (jsonb_typeof(provider_keys) = 'object')
);

-- =====================================================================
-- GAME INDEXES
-- =====================================================================

CREATE INDEX ix_game_week_season
    ON game (week_id, season_id);

CREATE INDEX ix_game_home_team
    ON game (season_id, home_team_id);

CREATE INDEX ix_game_away_team
    ON game (season_id, away_team_id);

CREATE INDEX ix_game_week_kickoff_status
    ON game (week_id, kickoff_at, status);
