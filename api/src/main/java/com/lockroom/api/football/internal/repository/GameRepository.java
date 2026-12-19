package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.Game;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameRepository extends Repository<Game, UUID> {
    Optional<Game> findById(UUID id);

    boolean existsById(UUID id);

    <S extends Game> S save(S entity);

    List<Game> findByWeekIdOrderByKickoffAtAsc(UUID weekId, Pageable pageable);
}
