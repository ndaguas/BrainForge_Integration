package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.domain.model.Institution;

import java.util.UUID;

public interface ChangeInstitutionStatusUseCase {
    Institution execute(UUID id, boolean active);
}
