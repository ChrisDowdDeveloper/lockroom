package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.Team;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface TeamRepository extends Repository<Team, UUID> {
    Optional<Team> findById(UUID id);
    boolean existsById(UUID id);
    <S extends Team> S save(S entity);
    Optional<Team> findByCode(String code);
}
