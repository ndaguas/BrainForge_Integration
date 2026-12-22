package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;

import java.util.UUID;

public interface ListFilteredEvaluationAttemptsUseCase {
    PageResult<EvaluationAttemptView> execute(UUID evaluationId, UUID courseId, UUID studentId, String status, PageQuery pageQuery);
}
