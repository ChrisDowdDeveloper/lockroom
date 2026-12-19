-- V4: groups (Architecture p. 10)
CREATE TABLE friend_group (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL,
    owner_user_id uuid NOT NULL,
    created_at timestamptz NOT NULL,
    archived_at timestamptz,
    CONSTRAINT fk_friend_group_owner FOREIGN KEY (owner_user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT
);
CREATE INDEX ix_friend_group_owner ON friend_group (owner_user_id);

CREATE TABLE group_member (
    group_id uuid NOT NULL,
    user_id uuid NOT NULL,
    role text NOT NULL,
    status text NOT NULL,
    joined_at timestamptz NOT NULL,
    left_at timestamptz,
    CONSTRAINT pk_group_member PRIMARY KEY (group_id, user_id),
    CONSTRAINT fk_group_member_group FOREIGN KEY (group_id)
        REFERENCES friend_group (id) ON DELETE RESTRICT,
    CONSTRAINT fk_group_member_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT,
    CONSTRAINT ck_group_member_role CHECK (role IN ('ADMIN', 'MEMBER')),
    CONSTRAINT ck_group_member_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
CREATE INDEX ix_group_member_user ON group_member (user_id);

CREATE TABLE group_season (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id uuid NOT NULL,
    season_id uuid NOT NULL,
    start_week_id uuid NOT NULL,
    status text NOT NULL,
    activated_at timestamptz,
    completed_at timestamptz,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_group_season_group_season UNIQUE (group_id, season_id),
    CONSTRAINT uq_group_season_id_group UNIQUE (id, group_id),
    CONSTRAINT uq_group_season_id_season UNIQUE (id, season_id),
    CONSTRAINT fk_group_season_group FOREIGN KEY (group_id)
        REFERENCES friend_group (id) ON DELETE RESTRICT,
    CONSTRAINT fk_group_season_season FOREIGN KEY (season_id)
        REFERENCES season (id) ON DELETE RESTRICT,
    CONSTRAINT fk_group_season_week FOREIGN KEY (start_week_id, season_id)
        REFERENCES week (id, season_id) ON DELETE RESTRICT,
    CONSTRAINT ck_group_season_status
        CHECK (status IN ('DRAFT', 'ACTIVE', 'COMPLETED'))
);
CREATE INDEX ix_group_season_season ON group_season (season_id);
CREATE INDEX ix_group_season_week ON group_season (start_week_id, season_id);

CREATE TABLE group_scoring_rule (
    group_season_id uuid PRIMARY KEY,
    regular_win integer NOT NULL DEFAULT 1,
    regular_loss integer NOT NULL DEFAULT 0,
    locks_enabled boolean NOT NULL DEFAULT true,
    lock_win integer NOT NULL DEFAULT 2,
    lock_loss integer NOT NULL DEFAULT -1,
    futures_enabled boolean NOT NULL DEFAULT true,
    future_win integer NOT NULL DEFAULT 3,
    future_loss integer NOT NULL DEFAULT 0,
    frozen_at timestamptz,
    CONSTRAINT fk_group_scoring_season FOREIGN KEY (group_season_id)
        REFERENCES group_season (id) ON DELETE RESTRICT,
    CONSTRAINT ck_group_scoring_bounds CHECK (
        regular_win BETWEEN -1000 AND 1000
        AND regular_loss BETWEEN -1000 AND 1000
        AND lock_win BETWEEN -1000 AND 1000
        AND lock_loss BETWEEN -1000 AND 1000
        AND future_win BETWEEN -1000 AND 1000
        AND future_loss BETWEEN -1000 AND 1000
    ),
    CONSTRAINT ck_group_scoring_order CHECK (
        regular_win >= regular_loss AND lock_win >= lock_loss
        AND future_win >= future_loss
    )
);

CREATE TABLE group_season_member (
    group_season_id uuid NOT NULL,
    group_id uuid NOT NULL,
    user_id uuid NOT NULL,
    enrolled_at timestamptz NOT NULL,
    status text NOT NULL,
    status_changed_at timestamptz NOT NULL,
    CONSTRAINT pk_group_season_member PRIMARY KEY (group_season_id, user_id),
    CONSTRAINT fk_gsm_group_season FOREIGN KEY (group_season_id, group_id)
        REFERENCES group_season (id, group_id) ON DELETE RESTRICT,
    CONSTRAINT fk_gsm_group_member FOREIGN KEY (group_id, user_id)
        REFERENCES group_member (group_id, user_id) ON DELETE RESTRICT,
    CONSTRAINT ck_gsm_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
CREATE INDEX ix_gsm_group_season_group
    ON group_season_member (group_season_id, group_id);
CREATE INDEX ix_gsm_group_user ON group_season_member (group_id, user_id);

CREATE TABLE group_invite (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_season_id uuid NOT NULL,
    inviter_user_id uuid NOT NULL,
    token_hash text NOT NULL,
    expires_at timestamptz NOT NULL,
    revoked_at timestamptz,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_group_invite_token UNIQUE (token_hash),
    CONSTRAINT fk_group_invite_inviter
        FOREIGN KEY (group_season_id, inviter_user_id)
        REFERENCES group_season_member (group_season_id, user_id)
        ON DELETE RESTRICT
);
CREATE INDEX ix_group_invite_inviter
    ON group_invite (group_season_id, inviter_user_id);
