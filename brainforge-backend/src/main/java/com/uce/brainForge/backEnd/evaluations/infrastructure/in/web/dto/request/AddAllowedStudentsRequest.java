package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record AddAllowedStudentsRequest(
        @NotEmpty(message = "studentIds must not be empty")
        List<UUID> studentIds
) {
}
