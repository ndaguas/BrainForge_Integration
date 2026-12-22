package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record EvaluationQuestionRequest(
        @Size(max = 100)
        String questionKey,

        @NotBlank(message = "prompt is required")
        String prompt,

        @DecimalMin(value = "0.01", message = "points must be > 0")
        BigDecimal points,

        @Min(0)
        Integer orderIndex,

        Map<String, Object> metadata,

        @Valid
        List<EvaluationQuestionOptionRequest> options
) {
}
