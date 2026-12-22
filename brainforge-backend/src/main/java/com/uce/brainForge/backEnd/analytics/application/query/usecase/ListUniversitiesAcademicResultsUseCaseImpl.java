package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListUniversitiesAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
public class ListUniversitiesAcademicResultsUseCaseImpl implements ListUniversitiesAcademicResultsUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListUniversitiesAcademicResultsUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<UniversityAcademicResultView> execute(String query, Boolean active) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        return readPort.listUniversityAcademicResults(normalized, active);
    }
}
