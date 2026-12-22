package com.uce.brainForge.backEnd.organization.application.command.dto;

import java.util.UUID;

public record UpdateDepartmentCommand(
        UUID id,
        UUID institutionId,
        String name,
        String code,
        String responsible
) {
}
