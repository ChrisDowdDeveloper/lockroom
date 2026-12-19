package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.PlayerGameStat;
import com.lockroom.api.football.internal.entity.PlayerGameStatId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface PlayerGameStatRepository extends Repository<PlayerGameStat, PlayerGameStatId> {
    Optional<PlayerGameStat> findById(PlayerGameStatId id);
    boolean existsById(PlayerGameStatId id);
    <S extends PlayerGameStat> S save(S entity);
    List<PlayerGameStat> findByGameIdAndPlayerId(UUID gameId, UUID playerId, Pageable pageable);
}
