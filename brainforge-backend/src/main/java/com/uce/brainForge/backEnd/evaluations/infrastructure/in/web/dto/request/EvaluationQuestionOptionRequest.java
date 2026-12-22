package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EvaluationQuestionOptionRequest(
        @NotBlank(message = "optionKey is required")
        @Size(max = 100)
        String optionKey,

        @NotBlank(message = "optionText is required")
        String optionText,

        Boolean correct,

        @Min(0)
        Integer orderIndex
) {
}
