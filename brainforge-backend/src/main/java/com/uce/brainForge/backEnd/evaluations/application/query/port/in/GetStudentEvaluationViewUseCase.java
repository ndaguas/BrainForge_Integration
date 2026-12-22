package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;

import java.util.UUID;

public interface GetStudentEvaluationViewUseCase {
    StudentEvaluationView execute(UUID id, UUID studentId);
}
