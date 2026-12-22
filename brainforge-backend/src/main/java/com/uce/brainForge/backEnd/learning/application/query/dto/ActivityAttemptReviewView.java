package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.util.List;
import java.util.Map;

public record ActivityAttemptReviewView(
        ActivityAttemptView attempt,
        String activityTitle,
        List<Map<String, Object>> questions
) {
}
