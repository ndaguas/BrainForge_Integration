package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateInstitutionCommand;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;

public interface UpdateInstitutionUseCase {
    Institution execute(UpdateInstitutionCommand command);
}
