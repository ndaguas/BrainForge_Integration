package com.uce.brainForge.backEnd.courses.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StudentModuleAccessView(
        UUID id,
        UUID moduleId,
        UUID courseId,
        UUID academicPeriodId,
        boolean periodVisible,
        UUID studentId,
        String moduleTitle,
        boolean enabled,
        boolean currentlyEnabled,
        OffsetDateTime enabledAt,
        OffsetDateTime disabledAt,
        OffsetDateTime expiresAt
) {
}
