package com.uce.brainForge.backEnd.aimodels.application.query.port.out;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;

import java.util.Optional;
import java.util.UUID;

public interface AiModelReadPort {
    Optional<AiModelView> findById(UUID id);

    boolean existsById(UUID id);

    PageResult<AiModelView> findFiltered(String modelType, Boolean activeOnly, PageQuery pageQuery);
}
