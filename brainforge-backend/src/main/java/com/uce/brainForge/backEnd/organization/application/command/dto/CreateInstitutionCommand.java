package com.uce.brainForge.backEnd.organization.application.command.dto;

public record CreateInstitutionCommand(
        String name,
        String code,
        String campus,
        String country,
        String city
) {
}
