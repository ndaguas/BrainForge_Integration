package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAllowedStudentView;

import java.util.List;
import java.util.UUID;

public interface ListEvaluationAllowedStudentsUseCase {
    List<EvaluationAllowedStudentView> execute(UUID evaluationId);
}
