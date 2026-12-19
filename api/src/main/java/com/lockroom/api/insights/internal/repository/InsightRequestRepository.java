package com.lockroom.api.insights.internal.repository;

import com.lockroom.api.insights.internal.entity.InsightRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface InsightRequestRepository extends Repository<InsightRequest, UUID> {
    Optional<InsightRequest> findById(UUID id);
    boolean existsById(UUID id);
    <S extends InsightRequest> S save(S entity);
    Optional<InsightRequest> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
    List<InsightRequest> findByUserIdAndWeekIdOrderByRequestedAtDesc(UUID userId, UUID weekId, Pageable pageable);
}
