package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.Player;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface PlayerRepository extends Repository<Player, UUID> {
    Optional<Player> findById(UUID id);
    boolean existsById(UUID id);
    <S extends Player> S save(S entity);
    List<Player> findByCurrentTeamIdOrderByFullNameAsc(UUID currentTeamId, Pageable pageable);
}
