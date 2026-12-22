package com.uce.brainForge.backEnd.notifications.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID userId,
        String title,
        String message,
        String type,
        boolean read,
        OffsetDateTime readAt,
        Map<String, Object> metadata,
        String sourceKey,
        OffsetDateTime createdAt
) {
    public static NotificationResponse fromDomain(Notification d) {
        return new NotificationResponse(
                d.getId(), d.getUserId(), d.getTitle(), d.getMessage(), d.getType().toDbValue(),
                d.isRead(), d.getReadAt(), d.getMetadata(), d.getSourceKey(), d.getCreatedAt()
        );
    }

    public static NotificationResponse fromView(NotificationView v) {
        return new NotificationResponse(
                v.id(), v.userId(), v.title(), v.message(), v.type(),
                v.read(), v.readAt(), v.metadata(), v.sourceKey(), v.createdAt()
        );
    }
}
