package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SelectEvaluationAnswerRequest(
        @NotBlank String questionKey,
        Object answer
) {
}
