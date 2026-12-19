package com.lockroom.api.markets.internal.repository;

import com.lockroom.api.markets.internal.entity.MarketResultRevision;
import com.lockroom.api.markets.internal.entity.MarketResultRevisionId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface MarketResultRevisionRepository extends Repository<MarketResultRevision, MarketResultRevisionId> {
    Optional<MarketResultRevision> findById(MarketResultRevisionId id);
    boolean existsById(MarketResultRevisionId id);
    List<MarketResultRevision> findByMarketIdOrderByRevisionDesc(UUID marketId, Pageable pageable);
}
