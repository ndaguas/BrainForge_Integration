package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseModuleRequest(
        @Size(max = 120)
        String moduleKey,

        @NotBlank(message = "title is required")
        @Size(max = 200)
        String title,

        String description,

        @Min(value = 0, message = "orderIndex must be >= 0")
        Integer orderIndex,

        @Size(max = 100)
        String disponibilidadTecnica,

        Boolean active
) {
}
