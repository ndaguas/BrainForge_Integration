package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record StartEvaluationAttemptRequest(
        @NotNull(message = "evaluationId is required")
        UUID evaluationId,

        @Size(max = 100)
        String accessCode,

        @Size(max = 50)
        String pinCode
) {
}
