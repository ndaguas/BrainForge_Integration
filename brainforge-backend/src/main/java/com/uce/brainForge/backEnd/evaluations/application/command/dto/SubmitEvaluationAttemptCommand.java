package com.uce.brainForge.backEnd.evaluations.application.command.dto;

import java.util.Map;
import java.util.UUID;

public record SubmitEvaluationAttemptCommand(
        UUID evaluationId,
        UUID studentId,
        UUID attemptId,
        Map<String, Object> answers,
        Map<UUID, UUID> selectedOptionByQuestionId
) {
}
