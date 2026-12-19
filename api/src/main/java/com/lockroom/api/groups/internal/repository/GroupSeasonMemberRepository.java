package com.lockroom.api.groups.internal.repository;

import com.lockroom.api.groups.internal.entity.GroupSeasonMember;
import com.lockroom.api.groups.internal.entity.GroupSeasonMemberId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupSeasonMemberRepository extends Repository<GroupSeasonMember, GroupSeasonMemberId> {
    Optional<GroupSeasonMember> findById(GroupSeasonMemberId id);
    boolean existsById(GroupSeasonMemberId id);
    <S extends GroupSeasonMember> S save(S entity);
    List<GroupSeasonMember> findByGroupSeasonId(UUID groupSeasonId, Pageable pageable);
}
