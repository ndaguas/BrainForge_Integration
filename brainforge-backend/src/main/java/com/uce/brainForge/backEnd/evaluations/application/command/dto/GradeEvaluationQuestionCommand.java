package com.uce.brainForge.backEnd.evaluations.application.command.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record GradeEvaluationQuestionCommand(
        UUID attemptId,
        UUID questionId,
        Boolean correct,
        BigDecimal pointsEarned
) {
}
