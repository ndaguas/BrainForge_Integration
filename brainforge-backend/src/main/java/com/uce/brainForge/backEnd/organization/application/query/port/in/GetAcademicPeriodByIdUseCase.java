package com.uce.brainForge.backEnd.organization.application.query.port.in;

import com.uce.brainForge.backEnd.organization.application.query.dto.AcademicPeriodView;

import java.util.UUID;

public interface GetAcademicPeriodByIdUseCase {
    AcademicPeriodView execute(UUID id);
}
