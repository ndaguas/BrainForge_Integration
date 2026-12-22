package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.CourseAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetCourseAcademicInformationUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetCourseAcademicInformationUseCaseImpl implements GetCourseAcademicInformationUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public GetCourseAcademicInformationUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public CourseAcademicInfoView execute(UUID courseId, AuthenticatedUser requester) {
        AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        return readPort.findCourseAcademicInfo(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found: " + courseId));
    }
}
