package com.uce.brainForge.backEnd.common.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppSetting {

    private final String key;
    private final Object value;
    private final String valueType;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static AppSetting create(String key, Object value, String valueType) {
        String normalizedKey = validateKey(key);
        String normalizedType = validateValueType(valueType);
        Object resolvedValue = value != null ? value : Map.of();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return AppSetting.builder()
                .key(normalizedKey)
                .value(resolvedValue)
                .valueType(normalizedType)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public AppSetting update(Object newValue, String newValueType) {
        String normalizedType = newValueType != null ? validateValueType(newValueType) : this.valueType;
        Object resolvedValue = newValue != null ? newValue : Map.of();
        return this.toBuilder()
                .value(resolvedValue)
                .valueType(normalizedType)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    private static String validateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new BusinessRuleException("INVALID_SETTING_KEY", "Setting key must not be blank");
        }
        String trimmed = key.trim();
        if (trimmed.length() > 150) {
            throw new BusinessRuleException("INVALID_SETTING_KEY", "Setting key must not exceed 150 characters");
        }
        return trimmed;
    }

    private static String validateValueType(String valueType) {
        if (valueType == null || valueType.isBlank()) {
            return "json";
        }
        String trimmed = valueType.trim();
        if (trimmed.length() > 30) {
            throw new BusinessRuleException("INVALID_SETTING_VALUE_TYPE", "Setting valueType must not exceed 30 characters");
        }
        return trimmed;
    }
}
