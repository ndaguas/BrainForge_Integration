package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record SubmitActivityAttemptCommand(
        UUID activityId,
        UUID studentId,
        UUID attemptId,
        Map<String, Object> progressData,
        BigDecimal score,
        Integer correctCount,
        Integer totalCount
) {
}
