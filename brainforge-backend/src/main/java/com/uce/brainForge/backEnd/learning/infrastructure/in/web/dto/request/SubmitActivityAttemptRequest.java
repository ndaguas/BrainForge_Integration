package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record SubmitActivityAttemptRequest(
        @NotNull(message = "activityId is required")
        UUID activityId,

        UUID attemptId,
        Map<String, Object> progressData,

        @DecimalMin("0.00")
        @DecimalMax("100.00")
        BigDecimal score,

        @Min(0)
        Integer correctCount,

        @Min(0)
        Integer totalCount
) {
}
