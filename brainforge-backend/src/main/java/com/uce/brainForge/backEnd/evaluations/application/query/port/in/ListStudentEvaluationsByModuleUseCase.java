package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;

import java.util.List;
import java.util.UUID;

public interface ListStudentEvaluationsByModuleUseCase {
    List<StudentEvaluationView> execute(UUID moduleId, UUID studentId);
}
