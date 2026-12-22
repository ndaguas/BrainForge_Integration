package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SelectActivityAnswerRequest(
        @NotBlank String questionKey,
        Object answer
) {
}
