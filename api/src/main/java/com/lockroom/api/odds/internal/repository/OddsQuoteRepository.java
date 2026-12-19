package com.lockroom.api.odds.internal.repository;

import com.lockroom.api.odds.internal.entity.OddsQuote;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface OddsQuoteRepository extends Repository<OddsQuote, UUID> {
    Optional<OddsQuote> findById(UUID id);
    boolean existsById(UUID id);
    <S extends OddsQuote> S save(S entity);
    List<OddsQuote> findByOutcomeIdOrderByObservedAtDesc(UUID outcomeId, Pageable pageable);
}
