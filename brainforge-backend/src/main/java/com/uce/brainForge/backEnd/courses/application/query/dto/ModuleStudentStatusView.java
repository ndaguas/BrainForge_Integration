package com.uce.brainForge.backEnd.courses.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ModuleStudentStatusView(
        UUID studentId,
        String studentFullName,
        String studentEmail,
        String enrollmentNumber,
        boolean courseAccessEnabled,
        boolean moduleEnabled,
        boolean currentlyEnabled,
        OffsetDateTime enabledAt,
        OffsetDateTime disabledAt,
        OffsetDateTime expiresAt,
        String notes
) {
}
