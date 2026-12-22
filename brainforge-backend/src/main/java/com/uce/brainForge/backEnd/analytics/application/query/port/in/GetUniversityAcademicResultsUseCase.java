package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;

import java.util.UUID;

public interface GetUniversityAcademicResultsUseCase {
    UniversityAcademicResultView execute(UUID institutionId);
}
