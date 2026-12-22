package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityCourseAcademicResultView;

import java.util.List;
import java.util.UUID;

public interface ListUniversityCoursesAcademicResultsUseCase {
    List<UniversityCourseAcademicResultView> execute(UUID institutionId, UUID academicPeriodId, String query, Boolean active);
}
