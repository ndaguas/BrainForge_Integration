package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EvaluationAttemptAnswerView(
        UUID attemptId,
        UUID questionId,
        UUID selectedOptionId,
        boolean correct,
        BigDecimal pointsEarned,
        OffsetDateTime answeredAt
) {
}
