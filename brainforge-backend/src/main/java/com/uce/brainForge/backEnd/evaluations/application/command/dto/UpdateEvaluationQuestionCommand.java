package com.uce.brainForge.backEnd.evaluations.application.command.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record UpdateEvaluationQuestionCommand(
        UUID evaluationId,
        UUID questionId,
        String questionKey,
        String prompt,
        BigDecimal points,
        Integer orderIndex,
        Map<String, Object> metadata
) {
}
