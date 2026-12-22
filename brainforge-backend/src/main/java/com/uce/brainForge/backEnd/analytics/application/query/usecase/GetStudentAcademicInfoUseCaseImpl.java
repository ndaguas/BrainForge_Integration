package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetStudentAcademicInfoUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetStudentAcademicInfoUseCaseImpl implements GetStudentAcademicInfoUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public GetStudentAcademicInfoUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public StudentAcademicInfoView execute(UUID courseId, UUID studentId, AuthenticatedUser requester) {
        if (requester.isStudent()) {
            if (!requester.userId().equals(studentId)) {
                throw new ForbiddenException("STUDENT_INFO_FORBIDDEN", "Students can only view their own academic summary");
            }
        } else {
            AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        }
        return readPort.findStudentAcademicInfo(courseId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("ENROLLMENT_NOT_FOUND",
                        "Student enrollment not found for course: " + courseId));
    }
}
