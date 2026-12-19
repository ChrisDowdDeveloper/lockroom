package com.lockroom.api.insights.internal.repository;

import com.lockroom.api.insights.internal.entity.InsightWeekQuota;
import com.lockroom.api.insights.internal.entity.InsightWeekQuotaId;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface InsightWeekQuotaRepository extends Repository<InsightWeekQuota, InsightWeekQuotaId> {
    Optional<InsightWeekQuota> findById(InsightWeekQuotaId id);
    boolean existsById(InsightWeekQuotaId id);
    <S extends InsightWeekQuota> S save(S entity);
}
