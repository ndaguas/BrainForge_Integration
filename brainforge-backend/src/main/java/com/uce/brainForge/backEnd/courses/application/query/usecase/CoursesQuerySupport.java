package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;

import java.util.UUID;

final class CoursesQuerySupport {

    private CoursesQuerySupport() {
    }

    static CourseView findCourseOrThrow(CourseReadPort courseReadPort, UUID courseId) {
        return courseReadPort.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found: " + courseId));
    }

    static void ensureCanManage(CourseView course, AuthenticatedUser requester) {
        if (requester == null) {
            throw new ForbiddenException("COURSE_FORBIDDEN", "Requester context missing");
        }
        if (requester.isAdmin()) {
            return;
        }
        boolean isOwner = requester.userId().equals(course.createdByUserId())
                || requester.userId().equals(course.professorId());
        if (!requester.isProfessor() || !isOwner) {
            throw new ForbiddenException("COURSE_FORBIDDEN", "You do not have permission to view management data for this course");
        }
    }
}
