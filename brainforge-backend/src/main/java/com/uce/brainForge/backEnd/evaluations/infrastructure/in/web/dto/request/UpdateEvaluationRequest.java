package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record UpdateEvaluationRequest(
        @Size(max = 200)
        String title,

        String instructions,
        List<Map<String, Object>> questions,

        @DecimalMin("0.00")
        @DecimalMax("100.00")
        BigDecimal passingScore,

        Boolean lockLabels,
        Boolean active,

        @Min(0)
        Integer maxAttempts,

        @Min(1)
        Integer durationMinutes,

        @Size(max = 50)
        String code,

        @Size(max = 100)
        String accessCode,

        Boolean requireAccessCode,

        @Size(max = 50)
        String pinCode,

        OffsetDateTime closingDate
) {
}
