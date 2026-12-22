package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GradeEvaluationAttemptRequest(
        @NotNull(message = "score is required")
        @DecimalMin("0.00")
        @DecimalMax("100.00")
        BigDecimal score,

        @Min(0)
        Integer correctCount,

        @Min(0)
        Integer totalCount
) {
}
