package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record SubmitEvaluationAttemptRequest(
        @NotNull(message = "evaluationId is required")
        UUID evaluationId,

        UUID attemptId,
        Map<String, Object> answers,
        Map<UUID, UUID> selectedOptionByQuestionId
) {
}
