package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;

import java.util.UUID;

public interface ListEvaluationsFilteredUseCase {
    PageResult<EvaluationView> execute(UUID moduleId, UUID courseId, Boolean active, String query, PageQuery pageQuery);
}
