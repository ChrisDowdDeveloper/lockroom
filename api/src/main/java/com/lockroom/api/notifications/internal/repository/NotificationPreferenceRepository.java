package com.lockroom.api.notifications.internal.repository;

import com.lockroom.api.notifications.internal.entity.NotificationPreference;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface NotificationPreferenceRepository extends Repository<NotificationPreference, UUID> {
    Optional<NotificationPreference> findById(UUID id);
    boolean existsById(UUID id);
    <S extends NotificationPreference> S save(S entity);
}
