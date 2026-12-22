package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InstitutionRequest(
        @NotBlank(message = "name is required")
        @Size(max = 200)
        String name,

        @Size(max = 50)
        String code,

        @Size(max = 160)
        String campus,

        @Size(max = 100)
        String country,

        @Size(max = 100)
        String city
) {
}
