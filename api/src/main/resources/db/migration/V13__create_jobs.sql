-- V13: jobs (Architecture p. 17)
CREATE TABLE job_run (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    job_name text NOT NULL,
    scheduled_for timestamptz NOT NULL,
    state text NOT NULL,
    started_at timestamptz,
    finished_at timestamptz,
    lease_until timestamptz,
    attempt_count integer NOT NULL,
    error_code text,
    metrics jsonb NOT NULL,
    CONSTRAINT uq_job_run_schedule UNIQUE (job_name, scheduled_for),
    CONSTRAINT ck_job_run_state CHECK (state IN ('RUNNING', 'SUCCEEDED', 'FAILED')),
    CONSTRAINT ck_job_run_attempts CHECK (attempt_count >= 0)
);
CREATE INDEX ix_job_run_job_time ON job_run (job_name, scheduled_for DESC);
CREATE INDEX ix_job_run_state_lease ON job_run (state, lease_until);
