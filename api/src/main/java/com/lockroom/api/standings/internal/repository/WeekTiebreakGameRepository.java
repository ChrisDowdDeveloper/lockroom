package com.lockroom.api.standings.internal.repository;

import com.lockroom.api.standings.internal.entity.WeekTiebreakGame;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface WeekTiebreakGameRepository extends Repository<WeekTiebreakGame, UUID> {
    Optional<WeekTiebreakGame> findById(UUID id);
    boolean existsById(UUID id);
    <S extends WeekTiebreakGame> S save(S entity);
}
