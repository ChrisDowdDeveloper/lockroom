package com.lockroom.api.groups.internal.repository;

import com.lockroom.api.groups.internal.entity.GroupInvite;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupInviteRepository extends Repository<GroupInvite, UUID> {
    Optional<GroupInvite> findById(UUID id);
    boolean existsById(UUID id);
    <S extends GroupInvite> S save(S entity);
    Optional<GroupInvite> findByTokenHash(String tokenHash);
}
