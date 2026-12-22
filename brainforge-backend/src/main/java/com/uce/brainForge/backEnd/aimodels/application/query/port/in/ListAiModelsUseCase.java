package com.uce.brainForge.backEnd.aimodels.application.query.port.in;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;

public interface ListAiModelsUseCase {
    PageResult<AiModelView> execute(String modelType, Boolean activeOnly, PageQuery pageQuery);
}
