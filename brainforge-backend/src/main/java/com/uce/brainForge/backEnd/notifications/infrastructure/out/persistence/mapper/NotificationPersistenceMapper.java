package com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;
import com.uce.brainForge.backEnd.notifications.domain.model.NotificationType;
import com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.entity.NotificationEntity;

public final class NotificationPersistenceMapper {

    private NotificationPersistenceMapper() {
    }

    public static Notification toDomain(NotificationEntity e) {
        return Notification.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .title(e.getTitle())
                .message(e.getMessage())
                .type(NotificationType.fromDbValue(e.getType()))
                .read(e.isRead())
                .readAt(e.getReadAt())
                .metadata(CollectionUtils.mutableMap(e.getMetadata()))
                .sourceKey(e.getSourceKey())
                .createdAt(e.getCreatedAt())
                .build();
    }

    public static NotificationEntity toEntity(Notification d) {
        NotificationEntity e = new NotificationEntity();
        e.setId(d.getId());
        e.setUserId(d.getUserId());
        e.setTitle(d.getTitle());
        e.setMessage(d.getMessage());
        e.setType(d.getType().toDbValue());
        e.setRead(d.isRead());
        e.setReadAt(d.getReadAt());
        e.setMetadata(CollectionUtils.mutableMap(d.getMetadata()));
        e.setSourceKey(d.getSourceKey());
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }
}
