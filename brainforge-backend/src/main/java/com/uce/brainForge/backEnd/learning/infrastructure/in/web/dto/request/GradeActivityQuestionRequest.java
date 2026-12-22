package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GradeActivityQuestionRequest(
        @NotBlank String questionKey,
        @NotNull Boolean correct,
        @DecimalMin("0.00") BigDecimal earnedPoints,
        String feedback
) {
}
