package com.lockroom.api.standings.internal.repository;

import com.lockroom.api.standings.internal.entity.GroupWeekAward;
import com.lockroom.api.standings.internal.entity.GroupWeekAwardId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupWeekAwardRepository extends Repository<GroupWeekAward, GroupWeekAwardId> {
    Optional<GroupWeekAward> findById(GroupWeekAwardId id);
    boolean existsById(GroupWeekAwardId id);
    List<GroupWeekAward> findByGroupSeasonIdAndWeekIdAndAwardRevision(UUID groupSeasonId, UUID weekId, Long awardRevision, Pageable pageable);
}
