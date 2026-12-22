package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseAcademicResultView;

import java.util.List;
import java.util.UUID;

public interface ListStudentCourseAcademicResultsUseCase {
    List<StudentCourseAcademicResultView> execute(UUID studentId, UUID courseId);
}
