package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckAcademicPeriodExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.AcademicPeriodReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CheckAcademicPeriodExistsUseCaseImpl implements CheckAcademicPeriodExistsUseCase {

    private final AcademicPeriodReadPort academicPeriodReadPort;

    public CheckAcademicPeriodExistsUseCaseImpl(AcademicPeriodReadPort academicPeriodReadPort) {
        this.academicPeriodReadPort = academicPeriodReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean execute(UUID id) {
        return id != null && academicPeriodReadPort.existsById(id);
    }
}
