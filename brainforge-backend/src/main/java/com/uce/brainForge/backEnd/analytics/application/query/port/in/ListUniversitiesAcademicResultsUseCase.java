package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;

import java.util.List;

public interface ListUniversitiesAcademicResultsUseCase {
    List<UniversityAcademicResultView> execute(String query, Boolean active);
}
