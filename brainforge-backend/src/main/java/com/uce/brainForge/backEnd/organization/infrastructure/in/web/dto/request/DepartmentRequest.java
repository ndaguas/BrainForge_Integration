package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record DepartmentRequest(
        @NotNull(message = "institutionId is required")
        UUID institutionId,

        @NotBlank(message = "name is required")
        @Size(max = 150)
        String name,

        @Size(max = 50)
        String code,

        @Size(max = 150)
        String responsible
) {
}
