package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCourseRequest(
        @NotBlank(message = "title is required")
        @Size(max = 200)
        String title,

        String description,

        @NotNull(message = "academicPeriodId is required")
        UUID academicPeriodId,

        UUID institutionId,
        UUID departmentId,
        UUID professorId,

        @NotBlank(message = "paralelo is required")
        @Size(max = 100)
        String paralelo,

        @Size(max = 50)
        String code
) {
}
