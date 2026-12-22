package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CreateActivityRequest(
        @NotNull(message = "moduleId is required")
        UUID moduleId,

        @NotBlank(message = "title is required")
        @Size(max = 200)
        String title,

        String instructions,
        List<Map<String, Object>> questions,

        @Min(0)
        Integer orderIndex,

        @Min(1)
        Integer durationMinutes,

        OffsetDateTime closingDate,

        @Min(0)
        Integer maxAttempts
) {
}
