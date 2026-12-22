package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;

import java.util.UUID;

public interface EnrollStudentByCodeUseCase {
    CourseStudent execute(String courseCode, UUID studentId);
}
