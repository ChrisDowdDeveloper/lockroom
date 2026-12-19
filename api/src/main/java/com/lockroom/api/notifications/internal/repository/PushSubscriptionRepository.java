package com.lockroom.api.notifications.internal.repository;

import com.lockroom.api.notifications.internal.entity.PushSubscription;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface PushSubscriptionRepository extends Repository<PushSubscription, UUID> {
    Optional<PushSubscription> findById(UUID id);
    boolean existsById(UUID id);
    <S extends PushSubscription> S save(S entity);
    List<PushSubscription> findByUserId(UUID userId, Pageable pageable);
}
