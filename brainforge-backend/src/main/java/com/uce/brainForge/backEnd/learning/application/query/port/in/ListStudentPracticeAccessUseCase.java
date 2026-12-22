package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.StudentPracticeAccessView;

import java.util.List;
import java.util.UUID;

public interface ListStudentPracticeAccessUseCase {
    List<StudentPracticeAccessView> execute(UUID studentId, UUID moduleId);
}
