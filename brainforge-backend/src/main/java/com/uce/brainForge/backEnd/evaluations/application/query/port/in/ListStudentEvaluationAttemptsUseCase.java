package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;

import java.util.List;
import java.util.UUID;

public interface ListStudentEvaluationAttemptsUseCase {
    List<EvaluationAttemptView> execute(UUID evaluationId, UUID studentId, AuthenticatedUser requester);
}
