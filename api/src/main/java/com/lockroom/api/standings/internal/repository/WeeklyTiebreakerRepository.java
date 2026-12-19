package com.lockroom.api.standings.internal.repository;

import com.lockroom.api.standings.internal.entity.WeeklyTiebreaker;
import com.lockroom.api.standings.internal.entity.WeeklyTiebreakerId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface WeeklyTiebreakerRepository extends Repository<WeeklyTiebreaker, WeeklyTiebreakerId> {
    Optional<WeeklyTiebreaker> findById(WeeklyTiebreakerId id);
    boolean existsById(WeeklyTiebreakerId id);
    <S extends WeeklyTiebreaker> S save(S entity);
    List<WeeklyTiebreaker> findByGroupSeasonIdAndWeekId(UUID groupSeasonId, UUID weekId, Pageable pageable);
}
