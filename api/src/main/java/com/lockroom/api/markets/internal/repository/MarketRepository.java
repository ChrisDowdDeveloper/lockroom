package com.lockroom.api.markets.internal.repository;

import com.lockroom.api.markets.internal.entity.Market;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface MarketRepository extends Repository<Market, UUID> {
    Optional<Market> findById(UUID id);
    boolean existsById(UUID id);
    <S extends Market> S save(S entity);
    Optional<Market> findByContractKey(String contractKey);
    List<Market> findByGameId(UUID gameId, Pageable pageable);
}
