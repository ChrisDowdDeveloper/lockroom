-- V12: notifications (Architecture pp. 16-17)
CREATE TABLE notification_preference (
    user_id uuid PRIMARY KEY,
    reminder_enabled boolean NOT NULL DEFAULT false,
    reminder_minutes integer NOT NULL DEFAULT 60,
    extra_reminder_minutes integer,
    challenge_enabled boolean NOT NULL DEFAULT false,
    weekly_award_enabled boolean NOT NULL DEFAULT false,
    in_app_enabled boolean NOT NULL DEFAULT true,
    web_push_enabled boolean NOT NULL DEFAULT false,
    CONSTRAINT fk_notification_preference_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT,
    CONSTRAINT ck_notification_reminder_minutes CHECK (reminder_minutes BETWEEN 5 AND 1440),
    CONSTRAINT ck_notification_extra_reminder CHECK (
        extra_reminder_minutes IS NULL
        OR (extra_reminder_minutes BETWEEN 5 AND 1440
            AND extra_reminder_minutes <> reminder_minutes)
    )
);

CREATE TABLE push_subscription (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    endpoint text NOT NULL,
    p256dh text NOT NULL,
    auth_secret text NOT NULL,
    active boolean NOT NULL,
    created_at timestamptz NOT NULL,
    last_seen_at timestamptz,
    CONSTRAINT uq_push_subscription_endpoint UNIQUE (endpoint),
    CONSTRAINT fk_push_subscription_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT
);
CREATE INDEX ix_push_subscription_user ON push_subscription (user_id);

CREATE TABLE notification (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    kind text NOT NULL,
    dedupe_key text NOT NULL,
    payload jsonb NOT NULL,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_notification_dedupe UNIQUE (user_id, kind, dedupe_key),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT
);
CREATE INDEX ix_notification_user_created ON notification (user_id, created_at DESC);

CREATE TABLE notification_delivery (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    notification_id uuid NOT NULL,
    channel text NOT NULL,
    push_subscription_id uuid,
    state text NOT NULL,
    attempt_count integer NOT NULL,
    next_attempt_at timestamptz,
    lease_until timestamptz,
    provider_message_id text,
    last_error text,
    delivered_at timestamptz,
    CONSTRAINT uq_notification_delivery UNIQUE NULLS NOT DISTINCT
        (notification_id, channel, push_subscription_id),
    CONSTRAINT fk_delivery_notification FOREIGN KEY (notification_id)
        REFERENCES notification (id) ON DELETE RESTRICT,
    CONSTRAINT fk_delivery_subscription FOREIGN KEY (push_subscription_id)
        REFERENCES push_subscription (id) ON DELETE RESTRICT,
    CONSTRAINT ck_delivery_channel CHECK (
        (channel = 'IN_APP' AND push_subscription_id IS NULL)
        OR (channel = 'WEB_PUSH' AND push_subscription_id IS NOT NULL)
    ),
    CONSTRAINT ck_delivery_state CHECK (
        state IN ('PENDING', 'SENDING', 'SENT', 'FAILED', 'SKIPPED')
    ),
    CONSTRAINT ck_delivery_attempts CHECK (attempt_count >= 0)
);
CREATE INDEX ix_delivery_subscription ON notification_delivery (push_subscription_id);
CREATE INDEX ix_delivery_due ON notification_delivery (state, next_attempt_at);
