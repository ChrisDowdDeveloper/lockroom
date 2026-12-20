package com.lockroom.api.jobs.internal.repository;

import com.lockroom.api.jobs.internal.entity.JobRun;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface JobRunRepository extends Repository<JobRun, UUID> {
    Optional<JobRun> findById(UUID id);
    boolean existsById(UUID id);
    <S extends JobRun> S save(S entity);
    Optional<JobRun> findByJobNameAndScheduledFor(String jobName, Instant scheduledFor);
}
