package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.GameResultRevision;
import com.lockroom.api.football.internal.entity.GameResultRevisionId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameResultRevisionRepository extends Repository<GameResultRevision, GameResultRevisionId> {

    Optional<GameResultRevision> findById(GameResultRevisionId id);

    boolean existsById(GameResultRevisionId id);

    List<GameResultRevision> findByGameIdOrderByRevisionDesc(UUID gameId, Pageable pageable);

}
