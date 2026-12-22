package com.uce.brainForge.backEnd.notifications.domain.repository;

import com.uce.brainForge.backEnd.notifications.domain.model.Notification;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    Notification save(Notification notification);

    Optional<Notification> findById(UUID id);

    Optional<Notification> findByUserIdAndSourceKey(UUID userId, String sourceKey);

    int markAllAsReadByUserId(UUID userId);

    void deleteById(UUID id);
}
