package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request;

public record AcademicPeriodFlagsRequest(
        Boolean visible,
        Boolean active
) {
}
