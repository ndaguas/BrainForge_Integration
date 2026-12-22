package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StudentPracticeAccessView(
        UUID id,
        UUID practiceId,
        UUID moduleId,
        UUID courseId,
        UUID academicPeriodId,
        boolean periodVisible,
        UUID studentId,
        String practiceTitle,
        boolean enabled,
        boolean currentlyEnabled,
        OffsetDateTime enabledAt,
        OffsetDateTime disabledAt,
        OffsetDateTime expiresAt
) {
}
