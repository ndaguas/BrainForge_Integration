package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.CoursePerformanceView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListCoursePerformanceUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListCoursePerformanceUseCaseImpl implements ListCoursePerformanceUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListCoursePerformanceUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<CoursePerformanceView> execute(UUID academicPeriodId, AuthenticatedUser requester) {
        UUID scopedProfessorId = requester.isAdmin() ? null : requester.userId();
        return readPort.listCoursePerformance(scopedProfessorId, academicPeriodId);
    }
}
