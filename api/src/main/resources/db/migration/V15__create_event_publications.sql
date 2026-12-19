-- V15: candidate for Spring Modulith 2.2.0 JDBC current standard schema.
-- BEFORE applying, compare to the PostgreSQL v2 schema in the resolved jar.
-- Use UPDATE completion mode; no archive table in this migration.
-- Do not silently apply this if the pinned resource differs.
CREATE TABLE event_publication (
    id uuid PRIMARY KEY,
    listener_id text NOT NULL,
    event_type text NOT NULL,
    serialized_event text NOT NULL,
    publication_date timestamptz NOT NULL,
    completion_date timestamptz,
    status text,
    completion_attempts integer,
    last_resubmission_date timestamptz
);
CREATE INDEX event_publication_serialized_event_hash_idx
    ON event_publication USING hash (serialized_event);
CREATE INDEX event_publication_by_completion_date_idx
    ON event_publication (completion_date);
