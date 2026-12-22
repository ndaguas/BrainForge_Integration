package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListUniversityCoursesAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListUniversityCoursesAcademicResultsUseCaseImpl implements ListUniversityCoursesAcademicResultsUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListUniversityCoursesAcademicResultsUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<UniversityCourseAcademicResultView> execute(UUID institutionId,
                                                            UUID academicPeriodId,
                                                            String query,
                                                            Boolean active) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        return readPort.listUniversityCourseResults(institutionId, academicPeriodId, normalized, active);
    }
}
