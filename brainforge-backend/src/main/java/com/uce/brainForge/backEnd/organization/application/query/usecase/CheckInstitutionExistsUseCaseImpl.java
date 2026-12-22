package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckInstitutionExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.InstitutionReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CheckInstitutionExistsUseCaseImpl implements CheckInstitutionExistsUseCase {

    private final InstitutionReadPort institutionReadPort;

    public CheckInstitutionExistsUseCaseImpl(InstitutionReadPort institutionReadPort) {
        this.institutionReadPort = institutionReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean execute(UUID id) {
        return id != null && institutionReadPort.existsById(id);
    }
}
