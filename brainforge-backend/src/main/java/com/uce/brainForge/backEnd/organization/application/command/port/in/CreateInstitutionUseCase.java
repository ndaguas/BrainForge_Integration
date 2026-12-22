package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.application.command.dto.CreateInstitutionCommand;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;

public interface CreateInstitutionUseCase {
    Institution execute(CreateInstitutionCommand command);
}
