package com.uce.brainForge.backEnd.courses.application.query.dto;

import java.util.UUID;

public record CourseStatisticsView(
        UUID courseId,
        long totalStudents,
        long activeAccessStudents,
        long totalModules,
        long activeModules,
        long studentsWithActiveEvaluations
) {
}
