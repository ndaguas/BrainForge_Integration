package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetUniversityAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetUniversityAcademicResultsUseCaseImpl implements GetUniversityAcademicResultsUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public GetUniversityAcademicResultsUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public UniversityAcademicResultView execute(UUID institutionId) {
        return readPort.findUniversityAcademicResult(institutionId)
                .orElseThrow(() -> new ResourceNotFoundException("INSTITUTION_NOT_FOUND",
                        "Institution not found: " + institutionId));
    }
}
