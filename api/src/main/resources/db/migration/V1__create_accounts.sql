-- =====================================================================
-- V1: accounts.app_user
-- Owner module: accounts
-- Source: Lockroom 1.0 Final Architecture, page 10
--
-- One row per signed-in identity. Deleting an account anonymizes the row
-- instead of removing it, so competition history keeps a stable UUID:
--   status       -> 'DELETED', deleted_at set
--   auth_subject -> irreversible tombstone (e.g. 'deleted:' || id)
--   username     -> tombstone (still unique)
--   email, avatar_url -> NULL
-- updated_at is maintained by the application (JPA), not a trigger.
-- =====================================================================

CREATE TABLE app_user (
                          id            uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
                          auth_issuer   text        NOT NULL,
                          auth_subject  text        NOT NULL,
                          email         text,
                          username      text        NOT NULL,
                          display_name  text        NOT NULL,
                          avatar_url    text,                                  -- NULL = default avatar
                          status        text        NOT NULL DEFAULT 'ACTIVE',
                          deleted_at    timestamptz,
                          created_at    timestamptz NOT NULL DEFAULT now(),
                          updated_at    timestamptz NOT NULL DEFAULT now(),

                          CONSTRAINT uq_app_user_auth
                              UNIQUE (auth_issuer, auth_subject),

                          CONSTRAINT ck_app_user_auth_not_blank
                              CHECK (btrim(auth_issuer) <> '' AND btrim(auth_subject) <> ''),

    -- format rules (length, allowed characters) live in the application;
    -- the database only rejects blank or padded values
                          CONSTRAINT ck_app_user_username_trimmed
                              CHECK (username <> '' AND username = btrim(username)),

                          CONSTRAINT ck_app_user_display_name_trimmed
                              CHECK (display_name <> '' AND display_name = btrim(display_name)),

                          CONSTRAINT ck_app_user_status
                              CHECK (status IN ('ACTIVE', 'DELETED')),

    -- deleted_at is set exactly when the account is deleted
                          CONSTRAINT ck_app_user_deleted_at
                              CHECK ((status = 'DELETED') = (deleted_at IS NOT NULL)),

    -- a deleted account keeps no contact or profile data
                          CONSTRAINT ck_app_user_deleted_anonymized
                              CHECK (
                                  status <> 'DELETED'
                                      OR (
                                      email IS NULL
                                          AND avatar_url IS NULL
                                          AND auth_subject = ('deleted:' || id::text)
                                          AND username = ('deleted:' || id::text)
                                          AND display_name = 'Deleted User'
                                      )
                                  )
);

-- usernames are unique regardless of case: "Chris" and "chris" collide
CREATE UNIQUE INDEX uq_app_user_username_lower
    ON app_user (lower(username));

-- email is looked up but not unique (page 10: unique only if verified and policy requires)
CREATE INDEX ix_app_user_email_lower
    ON app_user (lower(email))
    WHERE email IS NOT NULL;
