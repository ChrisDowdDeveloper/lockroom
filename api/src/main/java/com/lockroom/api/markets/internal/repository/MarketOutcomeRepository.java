package com.lockroom.api.markets.internal.repository;

import com.lockroom.api.markets.internal.entity.MarketOutcome;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface MarketOutcomeRepository extends Repository<MarketOutcome, UUID> {
    Optional<MarketOutcome> findById(UUID id);
    boolean existsById(UUID id);
    <S extends MarketOutcome> S save(S entity);
    List<MarketOutcome> findByMarketId(UUID marketId, Pageable pageable);
}
