package com.lockroom.api.groups.internal.repository;

import com.lockroom.api.groups.internal.entity.GroupSeason;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupSeasonRepository extends Repository<GroupSeason, UUID> {
    Optional<GroupSeason> findById(UUID id);
    boolean existsById(UUID id);
    <S extends GroupSeason> S save(S entity);
    Optional<GroupSeason> findByGroupIdAndSeasonId(UUID groupId, UUID seasonId);
}
