package com.lockroom.api.notifications.internal.repository;

import com.lockroom.api.notifications.internal.entity.Notification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface NotificationRepository extends Repository<Notification, UUID> {
    Optional<Notification> findById(UUID id);
    boolean existsById(UUID id);
    List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
