package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListCourseStudentsAcademicInfoUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListCourseStudentsAcademicInfoUseCaseImpl implements ListCourseStudentsAcademicInfoUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListCourseStudentsAcademicInfoUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<StudentAcademicInfoView> execute(UUID courseId,
                                                 String query,
                                                 Boolean accessEnabled,
                                                 AuthenticatedUser requester) {
        AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        return readPort.listCourseStudentsAcademicInfo(courseId, normalized, accessEnabled);
    }
}
