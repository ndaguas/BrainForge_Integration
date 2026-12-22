package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record GradeActivityQuestionCommand(
        UUID attemptId,
        String questionKey,
        Boolean correct,
        BigDecimal earnedPoints,
        String feedback
) {
}
