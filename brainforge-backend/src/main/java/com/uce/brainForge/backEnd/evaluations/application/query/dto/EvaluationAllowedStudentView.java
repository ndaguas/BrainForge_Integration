package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EvaluationAllowedStudentView(
        UUID evaluationId,
        UUID studentId,
        OffsetDateTime joinedAt
) {
}
