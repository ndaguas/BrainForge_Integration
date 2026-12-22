package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SubmitAccessRequestBody(
        @NotNull(message = "institutionId is required")
        UUID institutionId,

        UUID departmentId,

        @AssertTrue(message = "termsAccepted must be true")
        boolean termsAccepted
) {
}
