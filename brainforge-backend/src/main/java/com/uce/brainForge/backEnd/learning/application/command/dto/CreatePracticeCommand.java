package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.util.Map;
import java.util.UUID;

public record CreatePracticeCommand(
        UUID moduleId,
        String title,
        String description,
        String practiceType,
        UUID aiModelId,
        String instructions,
        Map<String, Object> content,
        Integer orderIndex
) {
}
