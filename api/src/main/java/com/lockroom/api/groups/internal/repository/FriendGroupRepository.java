package com.lockroom.api.groups.internal.repository;

import com.lockroom.api.groups.internal.entity.FriendGroup;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface FriendGroupRepository extends Repository<FriendGroup, UUID> {
    Optional<FriendGroup> findById(UUID id);
    boolean existsById(UUID id);
    <S extends FriendGroup> S save(S entity);
    List<FriendGroup> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId, Pageable pageable);
}
