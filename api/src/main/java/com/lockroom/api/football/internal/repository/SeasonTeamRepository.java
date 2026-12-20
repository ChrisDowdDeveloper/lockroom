package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.SeasonTeam;
import com.lockroom.api.football.internal.entity.SeasonTeamId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface SeasonTeamRepository extends Repository<SeasonTeam, SeasonTeamId> {
    Optional<SeasonTeam> findById(SeasonTeamId id);
    boolean existsById(SeasonTeamId id);
    <S extends SeasonTeam> S save(S entity);
    List<SeasonTeam> findBySeasonId(UUID seasonId, Pageable pageable);
}
