package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;

import java.util.UUID;

public interface ChangeAcademicPeriodFlagsUseCase {
    AcademicPeriod execute(UUID id, Boolean visible, Boolean active);
}
