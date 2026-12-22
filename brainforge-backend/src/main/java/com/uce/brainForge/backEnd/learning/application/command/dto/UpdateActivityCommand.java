package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UpdateActivityCommand(
        UUID activityId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        Integer orderIndex,
        Integer durationMinutes,
        OffsetDateTime closingDate,
        Integer maxAttempts,
        Boolean active
) {
}
