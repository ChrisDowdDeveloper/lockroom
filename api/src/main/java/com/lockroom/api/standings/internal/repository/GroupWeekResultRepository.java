package com.lockroom.api.standings.internal.repository;

import com.lockroom.api.standings.internal.entity.GroupWeekResult;
import com.lockroom.api.standings.internal.entity.GroupWeekResultId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupWeekResultRepository extends Repository<GroupWeekResult, GroupWeekResultId> {
    Optional<GroupWeekResult> findById(GroupWeekResultId id);
    boolean existsById(GroupWeekResultId id);
    <S extends GroupWeekResult> S save(S entity);
    List<GroupWeekResult> findByGroupSeasonId(UUID groupSeasonId, Pageable pageable);
}
