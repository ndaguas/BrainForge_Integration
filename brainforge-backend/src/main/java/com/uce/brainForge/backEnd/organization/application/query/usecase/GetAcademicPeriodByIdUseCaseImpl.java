package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.query.dto.AcademicPeriodView;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetAcademicPeriodByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.AcademicPeriodReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAcademicPeriodByIdUseCaseImpl implements GetAcademicPeriodByIdUseCase {

    private final AcademicPeriodReadPort academicPeriodReadPort;

    public GetAcademicPeriodByIdUseCaseImpl(AcademicPeriodReadPort academicPeriodReadPort) {
        this.academicPeriodReadPort = academicPeriodReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public AcademicPeriodView execute(UUID id) {
        return academicPeriodReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ACADEMIC_PERIOD_NOT_FOUND", "Academic period not found: " + id));
    }
}
