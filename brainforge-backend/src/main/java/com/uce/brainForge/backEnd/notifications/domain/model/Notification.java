package com.uce.brainForge.backEnd.notifications.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Notification {

    private final UUID id;
    private final UUID userId;
    private final String title;
    private final String message;
    private final NotificationType type;
    private final boolean read;
    private final OffsetDateTime readAt;
    private final Map<String, Object> metadata;
    private final String sourceKey;
    private final OffsetDateTime createdAt;

    public static Notification createNew(UUID userId,
                                         String title,
                                         String message,
                                         NotificationType type,
                                         Map<String, Object> metadata,
                                         String sourceKey) {
        if (userId == null) {
            throw new BusinessRuleException("INVALID_NOTIFICATION", "userId is required");
        }
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("INVALID_NOTIFICATION_TITLE", "title must not be blank");
        }
        String trimmedTitle = title.trim();
        if (trimmedTitle.length() > 200) {
            throw new BusinessRuleException("INVALID_NOTIFICATION_TITLE", "title must not exceed 200 characters");
        }
        if (message == null || message.isBlank()) {
            throw new BusinessRuleException("INVALID_NOTIFICATION_MESSAGE", "message must not be blank");
        }
        String normalizedSourceKey = (sourceKey == null || sourceKey.isBlank()) ? null : sourceKey.trim();
        return Notification.builder()
                .id(null)
                .userId(userId)
                .title(trimmedTitle)
                .message(message.trim())
                .type(type != null ? type : NotificationType.SYSTEM)
                .read(false)
                .readAt(null)
                .metadata(CollectionUtils.mutableMap(metadata))
                .sourceKey(normalizedSourceKey)
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Notification markAsRead() {
        if (this.read) {
            return this;
        }
        return this.toBuilder()
                .read(true)
                .readAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Map<String, Object> getMetadata() {
        return CollectionUtils.unmodifiableMap(metadata);
    }
}
