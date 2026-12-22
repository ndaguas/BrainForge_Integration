package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.util.Map;
import java.util.UUID;

public record UpdatePracticeCommand(
        UUID practiceId,
        String title,
        String description,
        String practiceType,
        UUID aiModelId,
        String instructions,
        Map<String, Object> content,
        Integer orderIndex,
        Boolean active
) {
}
