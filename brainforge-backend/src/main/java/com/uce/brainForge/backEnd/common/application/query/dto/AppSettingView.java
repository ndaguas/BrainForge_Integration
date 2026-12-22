package com.uce.brainForge.backEnd.common.application.query.dto;

import java.time.OffsetDateTime;

public record AppSettingView(
        String key,
        Object value,
        String valueType,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
