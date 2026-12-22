package com.uce.brainForge.backEnd.identity.domain.model;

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
public class UserPreference {

    private final UUID userId;
    private final Map<String, Object> preferences;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static UserPreference create(UUID userId, Map<String, Object> preferences) {
        if (userId == null) {
            throw new BusinessRuleException("INVALID_USER_PREFERENCE", "userId is required");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return UserPreference.builder()
                .userId(userId)
                .preferences(CollectionUtils.mutableMap(preferences))
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public UserPreference replace(Map<String, Object> newPreferences) {
        return this.toBuilder()
                .preferences(CollectionUtils.mutableMap(newPreferences))
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public UserPreference merge(Map<String, Object> patch) {
        Map<String, Object> merged = CollectionUtils.mutableMap(this.preferences);
        if (patch != null) {
            merged.putAll(patch);
        }
        return this.toBuilder()
                .preferences(merged)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Map<String, Object> getPreferences() {
        return CollectionUtils.unmodifiableMap(preferences);
    }
}
