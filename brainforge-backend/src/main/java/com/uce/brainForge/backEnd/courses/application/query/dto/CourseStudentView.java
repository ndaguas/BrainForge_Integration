package com.uce.brainForge.backEnd.courses.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CourseStudentView(
        UUID courseId,
        UUID studentId,
        String studentFullName,
        String studentEmail,
        String enrollmentNumber,
        boolean accessEnabled,
        OffsetDateTime enrolledAt
) {
}
