package com.lockroom.api.groups.internal.repository;

import com.lockroom.api.groups.internal.entity.GroupMember;
import com.lockroom.api.groups.internal.entity.GroupMemberId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupMemberRepository extends Repository<GroupMember, GroupMemberId> {
    Optional<GroupMember> findById(GroupMemberId id);
    boolean existsById(GroupMemberId id);
    <S extends GroupMember> S save(S entity);
    List<GroupMember> findByGroupId(UUID groupId, Pageable pageable);
}
