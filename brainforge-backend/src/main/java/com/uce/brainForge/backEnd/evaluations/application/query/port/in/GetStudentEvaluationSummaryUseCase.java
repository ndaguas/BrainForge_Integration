package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationSummaryView;

import java.util.UUID;

public interface GetStudentEvaluationSummaryUseCase {
    StudentEvaluationSummaryView execute(UUID evaluationId, UUID studentId, AuthenticatedUser requester);
}
