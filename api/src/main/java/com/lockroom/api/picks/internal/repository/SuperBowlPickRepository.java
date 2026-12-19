package com.lockroom.api.picks.internal.repository;

import com.lockroom.api.picks.internal.entity.SuperBowlPick;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface SuperBowlPickRepository extends Repository<SuperBowlPick, UUID> {
    Optional<SuperBowlPick> findById(UUID id);
    boolean existsById(UUID id);
    <S extends SuperBowlPick> S save(S entity);
    Optional<SuperBowlPick> findByGroupSeasonIdAndUserId(UUID groupSeasonId, UUID userId);
}
