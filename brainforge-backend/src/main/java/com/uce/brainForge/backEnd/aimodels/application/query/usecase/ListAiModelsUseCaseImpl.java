package com.uce.brainForge.backEnd.aimodels.application.query.usecase;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.ListAiModelsUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.out.AiModelReadPort;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

public class ListAiModelsUseCaseImpl implements ListAiModelsUseCase {

    private final AiModelReadPort aiModelReadPort;

    public ListAiModelsUseCaseImpl(AiModelReadPort aiModelReadPort) {
        this.aiModelReadPort = aiModelReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<AiModelView> execute(String modelType, Boolean activeOnly, PageQuery pageQuery) {
        String normalizedType = (modelType != null && !modelType.isBlank())
                ? modelType.trim().toLowerCase(Locale.ROOT)
                : null;
        return aiModelReadPort.findFiltered(normalizedType, activeOnly, pageQuery);
    }
}
