package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnrollByCodeRequest(
        @NotBlank(message = "courseCode is required")
        @Size(max = 50)
        String courseCode
) {
}
