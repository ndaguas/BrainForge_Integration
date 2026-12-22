package com.uce.brainForge.backEnd.organization.application.command.dto;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateAcademicPeriodCommand(
        UUID id,
        UUID institutionId,
        String code,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        Boolean visible,
        Boolean active
) {
}
