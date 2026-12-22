package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetInstitutionByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.InstitutionReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetInstitutionByIdUseCaseImpl implements GetInstitutionByIdUseCase {

    private final InstitutionReadPort institutionReadPort;

    public GetInstitutionByIdUseCaseImpl(InstitutionReadPort institutionReadPort) {
        this.institutionReadPort = institutionReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public InstitutionView execute(UUID id) {
        return institutionReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + id));
    }
}
