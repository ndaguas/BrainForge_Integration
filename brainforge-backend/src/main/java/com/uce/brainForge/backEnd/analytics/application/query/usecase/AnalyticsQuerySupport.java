package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

final class AnalyticsQuerySupport {

    static final String XLSX_MIME = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static final String PDF_MIME = "application/pdf";

    private AnalyticsQuerySupport() {
    }

    static void ensureCanAccessCourse(AcademicAnalyticsReadPort readPort, UUID courseId, AuthenticatedUser requester) {
        if (!readPort.courseExists(courseId)) {
            throw new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found: " + courseId);
        }
        if (requester == null) {
            throw new ForbiddenException("COURSE_FORBIDDEN", "Requester context missing");
        }
        if (requester.isAdmin()) {
            return;
        }
        if (!requester.isProfessor() || !readPort.canUserManageCourse(courseId, requester.userId())) {
            throw new ForbiddenException("COURSE_FORBIDDEN", "You do not have permission to access reports for this course");
        }
    }

    static String fmtDecimal(BigDecimal value) {
        return value != null ? value.toPlainString() : "-";
    }

    static String fmtDate(OffsetDateTime dt) {
        return dt != null ? dt.toString() : "-";
    }

    static String fmtText(String value) {
        return value != null ? value : "";
    }
}
