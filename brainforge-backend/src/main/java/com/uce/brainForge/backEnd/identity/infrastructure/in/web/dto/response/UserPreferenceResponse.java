package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserPreferenceView;
import com.uce.brainForge.backEnd.identity.domain.model.UserPreference;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record UserPreferenceResponse(
        UUID userId,
        Map<String, Object> preferences,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static UserPreferenceResponse fromDomain(UserPreference d) {
        return new UserPreferenceResponse(d.getUserId(), d.getPreferences(), d.getCreatedAt(), d.getUpdatedAt());
    }

    public static UserPreferenceResponse fromView(UserPreferenceView v) {
        return new UserPreferenceResponse(v.userId(), v.preferences(), v.createdAt(), v.updatedAt());
    }
}
