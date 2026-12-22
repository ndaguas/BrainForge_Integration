package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record GradeEvaluationQuestionRequest(
        @NotNull UUID questionId,
        @NotNull Boolean correct,
        @DecimalMin("0.00") BigDecimal pointsEarned
) {
}
