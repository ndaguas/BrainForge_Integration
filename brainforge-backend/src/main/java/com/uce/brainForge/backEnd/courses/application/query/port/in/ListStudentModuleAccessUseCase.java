package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.courses.application.query.dto.StudentModuleAccessView;

import java.util.List;
import java.util.UUID;

public interface ListStudentModuleAccessUseCase {
    List<StudentModuleAccessView> execute(UUID studentId, UUID courseId);
}
