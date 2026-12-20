package com.lockroom.api.notifications.internal.repository;

import com.lockroom.api.notifications.internal.entity.NotificationDelivery;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface NotificationDeliveryRepository extends Repository<NotificationDelivery, UUID> {
    Optional<NotificationDelivery> findById(UUID id);
    boolean existsById(UUID id);
    <S extends NotificationDelivery> S save(S entity);
    List<NotificationDelivery> findByNotificationId(UUID notificationId, Pageable pageable);
}
