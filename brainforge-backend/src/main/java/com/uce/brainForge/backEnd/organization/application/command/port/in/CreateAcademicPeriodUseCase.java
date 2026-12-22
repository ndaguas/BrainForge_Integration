package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.application.command.dto.CreateAcademicPeriodCommand;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;

public interface CreateAcademicPeriodUseCase {
    AcademicPeriod execute(CreateAcademicPeriodCommand command);
}
