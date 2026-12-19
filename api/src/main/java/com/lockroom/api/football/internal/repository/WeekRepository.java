package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.Week;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface WeekRepository extends Repository<Week, UUID> {
    Optional<Week> findById(UUID id);
    boolean existsById(UUID id);
    <S extends Week> S save(S entity);
    List<Week> findBySeasonIdOrderBySequenceAsc(UUID seasonId, Pageable pageable);
}
