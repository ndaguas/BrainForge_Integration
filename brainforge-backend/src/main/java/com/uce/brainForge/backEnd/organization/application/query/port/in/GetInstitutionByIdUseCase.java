package com.uce.brainForge.backEnd.organization.application.query.port.in;

import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;

import java.util.UUID;

public interface GetInstitutionByIdUseCase {
    InstitutionView execute(UUID id);
}
