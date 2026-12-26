package com.lockroom.api.odds.internal.repository;

import com.lockroom.api.odds.internal.entity.Sportsbook;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface SportsbookRepository extends Repository<Sportsbook, UUID> {
    Optional<Sportsbook> findById(UUID id);
    boolean existsById(UUID id);
    <S extends Sportsbook> S save(S entity);
    Optional<Sportsbook> findByCode(String code);
    List<Sportsbook> findAll();
}
