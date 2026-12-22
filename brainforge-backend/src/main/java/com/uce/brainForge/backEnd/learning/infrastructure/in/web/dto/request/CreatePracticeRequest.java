package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

public record CreatePracticeRequest(
        @NotNull(message = "moduleId is required")
        UUID moduleId,

        @NotBlank(message = "title is required")
        @Size(max = 200)
        String title,

        String description,

        @Size(max = 50)
        String practiceType,

        UUID aiModelId,
        String instructions,
        Map<String, Object> content,

        @Min(0)
        Integer orderIndex
) {
}
