package com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AiModelResponse(
        UUID id,
        String name,
        String modelType,
        String version,
        String framework,
        String description,
        String artifactUri,
        String artifactHash,
        Map<String, Object> configuration,
        Map<String, Object> metrics,
        boolean active,
        UUID createdByUserId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AiModelResponse fromDomain(AiModel d) {
        return new AiModelResponse(
                d.getId(), d.getName(), d.getModelType().toDbValue(), d.getVersion(),
                d.getFramework(), d.getDescription(), d.getArtifactUri(), d.getArtifactHash(),
                d.getConfiguration(), d.getMetrics(), d.isActive(),
                d.getCreatedByUserId(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static AiModelResponse fromView(AiModelView v) {
        return new AiModelResponse(
                v.id(), v.name(), v.modelType(), v.version(),
                v.framework(), v.description(), v.artifactUri(), v.artifactHash(),
                v.configuration(), v.metrics(), v.active(),
                v.createdByUserId(), v.createdAt(), v.updatedAt()
        );
    }
}
