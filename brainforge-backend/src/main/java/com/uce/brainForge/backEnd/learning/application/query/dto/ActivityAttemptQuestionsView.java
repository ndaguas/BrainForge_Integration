package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ActivityAttemptQuestionsView(
        UUID attemptId,
        UUID activityId,
        String title,
        String instructions,
        Integer durationMinutes,
        List<Map<String, Object>> questions,
        Map<String, Object> savedAnswers
) {
}
