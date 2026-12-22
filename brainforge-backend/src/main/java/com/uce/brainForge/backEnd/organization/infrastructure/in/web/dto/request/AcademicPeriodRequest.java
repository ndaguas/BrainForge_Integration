package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record AcademicPeriodRequest(
        UUID institutionId,

        @NotBlank(message = "code is required")
        @Size(max = 50)
        String code,

        @NotBlank(message = "name is required")
        @Size(max = 150)
        String name,

        @NotNull(message = "startDate is required")
        LocalDate startDate,

        @NotNull(message = "endDate is required")
        LocalDate endDate,

        Boolean visible,
        Boolean active
) {
}
