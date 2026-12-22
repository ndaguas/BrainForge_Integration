package com.uce.brainForge.backEnd.organization.application.command.dto;

import java.util.UUID;

public record UpdateInstitutionCommand(
        UUID id,
        String name,
        String code,
        String campus,
        String country,
        String city
) {
}
