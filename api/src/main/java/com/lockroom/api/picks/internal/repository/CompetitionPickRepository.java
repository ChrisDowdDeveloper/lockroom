package com.lockroom.api.picks.internal.repository;

import com.lockroom.api.picks.internal.entity.CompetitionPick;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface CompetitionPickRepository extends Repository<CompetitionPick, UUID> {
    Optional<CompetitionPick> findById(UUID id);
    boolean existsById(UUID id);
    <S extends CompetitionPick> S save(S entity);
    Optional<CompetitionPick> findByGroupSeasonIdAndUserIdAndGameId(UUID groupSeasonId, UUID userId, UUID gameId);
    List<CompetitionPick> findByGroupSeasonIdAndWeekId(UUID groupSeasonId, UUID weekId, Pageable pageable);
}
