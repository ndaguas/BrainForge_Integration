package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStudentView;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CourseStudentResponse(
        UUID courseId,
        UUID studentId,
        String studentFullName,
        String studentEmail,
        String enrollmentNumber,
        boolean accessEnabled,
        OffsetDateTime enrolledAt
) {
    public static CourseStudentResponse fromDomain(CourseStudent d) {
        return new CourseStudentResponse(
                d.getCourseId(), d.getStudentId(), null, null,
                d.getEnrollmentNumber(), d.isAccessEnabled(), d.getEnrolledAt()
        );
    }

    public static CourseStudentResponse fromView(CourseStudentView v) {
        return new CourseStudentResponse(
                v.courseId(), v.studentId(), v.studentFullName(), v.studentEmail(),
                v.enrollmentNumber(), v.accessEnabled(), v.enrolledAt()
        );
    }
}
