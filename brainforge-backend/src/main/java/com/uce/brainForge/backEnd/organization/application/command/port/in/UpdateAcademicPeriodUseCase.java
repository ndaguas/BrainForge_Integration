package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateAcademicPeriodCommand;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;

public interface UpdateAcademicPeriodUseCase {
    AcademicPeriod execute(UpdateAcademicPeriodCommand command);
}
