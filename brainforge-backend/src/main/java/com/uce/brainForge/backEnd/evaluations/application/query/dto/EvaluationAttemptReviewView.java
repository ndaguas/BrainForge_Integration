package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.util.List;

public record EvaluationAttemptReviewView(
        EvaluationAttemptView attempt,
        List<EvaluationAttemptAnswerView> normalizedAnswers
) {
}
