package com.uce.brainForge.backEnd.monitoring.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class SystemLog {
    private final UUID id;
    private final LogLevel level;
    private final String category;
    private final String action;
    private final UUID actorUserId;
    private final String resourceType;
    private final String resourceId;
    private final String message;
    private final Map<String, Object> details;
    private final String ipAddress;
    private final OffsetDateTime createdAt;

    public static SystemLog create(LogLevel level,
                                   String category,
                                   String action,
                                   UUID actorUserId,
                                   String resourceType,
                                   String resourceId,
                                   String message,
                                   Map<String, Object> details,
                                   String ipAddress) {
        if (action == null || action.isBlank()) {
            throw new BusinessRuleException("LOG_ACTION_REQUIRED", "System log action must not be blank");
        }
        if (message == null || message.isBlank()) {
            throw new BusinessRuleException("LOG_MESSAGE_REQUIRED", "System log message must not be blank");
        }
        String cleanCategory = (category != null && !category.isBlank()) ? category.trim() : "system";
        return SystemLog.builder()
                .level(level != null ? level : LogLevel.INFO)
                .category(cleanCategory.length() > 60 ? cleanCategory.substring(0, 60) : cleanCategory)
                .action(action.trim().length() > 120 ? action.trim().substring(0, 120) : action.trim())
                .actorUserId(actorUserId)
                .resourceType(resourceType != null && !resourceType.isBlank() ? resourceType.trim() : null)
                .resourceId(resourceId != null && !resourceId.isBlank() ? resourceId.trim() : null)
                .message(message.trim())
                .details(CollectionUtils.unmodifiableMap(details))
                .ipAddress(ipAddress != null && !ipAddress.isBlank() ? ipAddress.trim() : null)
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }
}
