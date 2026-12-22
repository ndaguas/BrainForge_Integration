package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseProgressView;

import java.util.List;
import java.util.UUID;

public interface ListStudentCoursesProgressUseCase {
    List<StudentCourseProgressView> execute(UUID studentId);
}
