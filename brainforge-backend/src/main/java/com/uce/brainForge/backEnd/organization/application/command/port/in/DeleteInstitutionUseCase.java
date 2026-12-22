package com.uce.brainForge.backEnd.organization.application.command.port.in;

import java.util.UUID;

public interface DeleteInstitutionUseCase {
    void execute(UUID id);
}
