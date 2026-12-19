package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.Season;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface SeasonRepository extends Repository<Season, UUID> {
    Optional<Season> findById(UUID id);
    boolean existsById(UUID id);
    <S extends Season> S save(S entity);
    Optional<Season> findByYear(Integer year);
}
