package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EvaluationAttemptQuestionsView(
        UUID attemptId,
        UUID evaluationId,
        String title,
        String instructions,
        Integer durationMinutes,
        OffsetDateTime deadlineAt,
        List<Map<String, Object>> questions,
        Map<String, Object> savedAnswers
) {
}
