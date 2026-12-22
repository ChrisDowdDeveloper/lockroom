package com.lockroom.api.football;

import java.time.Instant;
import java.util.UUID;

public record GameResultRecorded(UUID eventId, Instant occuredAt, int schemaVersion,
                                 UUID correlationId, UUID gameId, UUID weekId, UUID seasonId, long resultRevision,
                                 String status, Integer homeScore, Integer awayScore) {}
