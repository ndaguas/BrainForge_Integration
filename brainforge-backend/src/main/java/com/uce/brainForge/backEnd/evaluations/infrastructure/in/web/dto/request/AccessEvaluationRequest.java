package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccessEvaluationRequest(
        @NotBlank(message = "code is required")
        @Size(max = 50)
        String code,

        @Size(max = 100)
        String accessCode,

        @Size(max = 50)
        String pinCode
) {
}
