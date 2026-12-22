package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record StudentEvaluationSummaryView(
        UUID evaluationId,
        UUID studentId,
        int totalAttempts,
        int maxAttempts,
        BigDecimal bestScore,
        BigDecimal averageScore,
        boolean passed,
        List<EvaluationAttemptView> attempts
) {
}
