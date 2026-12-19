-- =====================================================================
-- V3: Football results and statistics
-- Owner module: football
-- Source: Lockroom 1.0 Final Architecture, page 12
-- =====================================================================

-- =====================================================================
-- GAME RESULT REVISION
-- =====================================================================

CREATE TABLE game_result_revision (
                                      game_id            uuid NOT NULL,
                                      revision           bigint NOT NULL,
                                      status             text NOT NULL,
                                      home_score         integer,
                                      away_score         integer,
                                      source_fingerprint text NOT NULL,
                                      recorded_at        timestamptz NOT NULL,

                                      CONSTRAINT pk_game_result_revision
                                          PRIMARY KEY (game_id, revision),

                                      CONSTRAINT fk_game_result_revision_game
                                          FOREIGN KEY (game_id)
                                              REFERENCES game (id)
                                              ON DELETE RESTRICT,

                                      CONSTRAINT uq_game_result_revision_source
                                          UNIQUE (game_id, source_fingerprint),

                                      CONSTRAINT ck_game_result_revision_number
                                          CHECK (revision > 0),

                                      CONSTRAINT ck_game_result_revision_status
                                          CHECK (
                                              status IN (
                                                         'FINAL',
                                                         'CANCELLED',
                                                         'RETRACTED'
                                                  )
                                              ),

                                      CONSTRAINT ck_game_result_revision_scores
                                          CHECK (
                                              (home_score IS NULL OR home_score >= 0)
                                                  AND
                                              (away_score IS NULL OR away_score >= 0)
                                              ),

                                      CONSTRAINT ck_game_result_revision_final_scores
                                          CHECK (
                                              status <> 'FINAL'
                                                  OR (
                                                  home_score IS NOT NULL
                                                      AND away_score IS NOT NULL
                                                  )
                                              )
);

-- =====================================================================
-- INJURY REPORT
-- =====================================================================

CREATE TABLE injury_report (
                               id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                               player_id       uuid NOT NULL,
                               game_id         uuid,
                               reported_at     timestamptz NOT NULL,
                               status          text NOT NULL,
                               detail          text,
                               provider_key    text NOT NULL,
                               source_revision text NOT NULL,

                               CONSTRAINT fk_injury_report_player
                                   FOREIGN KEY (player_id)
                                       REFERENCES player (id)
                                       ON DELETE RESTRICT,

                               CONSTRAINT fk_injury_report_game
                                   FOREIGN KEY (game_id)
                                       REFERENCES game (id)
                                       ON DELETE RESTRICT,

                               CONSTRAINT uq_injury_report_source
                                   UNIQUE (
                                           provider_key,
                                           source_revision,
                                           player_id,
                                           reported_at
                                       )
);

CREATE INDEX ix_injury_report_player_reported
    ON injury_report (player_id, reported_at DESC);

CREATE INDEX ix_injury_report_game
    ON injury_report (game_id);

-- =====================================================================
-- PLAYER GAME STAT
-- =====================================================================

CREATE TABLE player_game_stat (
                                  game_id         uuid NOT NULL,
                                  player_id       uuid NOT NULL,
                                  stat_code       text NOT NULL,
                                  value           numeric(12, 4) NOT NULL,
                                  source_revision bigint NOT NULL,
                                  final           boolean NOT NULL,
                                  recorded_at     timestamptz NOT NULL,

                                  CONSTRAINT pk_player_game_stat
                                      PRIMARY KEY (
                                                   game_id,
                                                   player_id,
                                                   stat_code
                                          ),

                                  CONSTRAINT fk_player_game_stat_game
                                      FOREIGN KEY (game_id)
                                          REFERENCES game (id)
                                          ON DELETE RESTRICT,

                                  CONSTRAINT fk_player_game_stat_player
                                      FOREIGN KEY (player_id)
                                          REFERENCES player (id)
                                          ON DELETE RESTRICT,

                                  CONSTRAINT ck_player_game_stat_source_revision
                                      CHECK (source_revision >= 0)
);

CREATE INDEX ix_player_game_stat_player
    ON player_game_stat (player_id);
