package com.lockroom.api.football;

import java.time.Instant;
import java.util.UUID;

// Committed schedule/status revision
public record GameScheduleChanged(UUID eventId, Instant occurredAt, int schemaVersion,
                                  UUID correlationId, UUID gameId, UUID weekId, UUID seasonId, long scheduleRevision,
                                  Instant oldKickoff, Instant newKickoff, String status) {}
