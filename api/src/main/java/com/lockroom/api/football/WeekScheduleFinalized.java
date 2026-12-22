package com.lockroom.api.football;

import java.time.Instant;
import java.util.UUID;

// Schedule completeness
public record WeekScheduleFinalized(UUID eventId, Instant occurredAt, int schemaVersion, UUID correlationId,
                                       UUID weekId, UUID seasonId, long scheduleRevision) {}
