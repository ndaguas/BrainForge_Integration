package com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModelType;
import com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.entity.AiModelEntity;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;

public final class AiModelPersistenceMapper {

    private AiModelPersistenceMapper() {
    }

    public static AiModel toDomain(AiModelEntity e) {
        return AiModel.builder()
                .id(e.getId())
                .name(e.getName())
                .modelType(AiModelType.fromDbValue(e.getModelType()))
                .version(e.getVersion())
                .framework(e.getFramework())
                .description(e.getDescription())
                .artifactUri(e.getArtifactUri())
                .artifactHash(e.getArtifactHash())
                .configuration(CollectionUtils.mutableMap(e.getConfiguration()))
                .metrics(CollectionUtils.mutableMap(e.getMetrics()))
                .active(e.isActive())
                .createdByUserId(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static AiModelEntity toEntity(AiModel d) {
        AiModelEntity e = new AiModelEntity();
        e.setId(d.getId());
        e.setName(d.getName());
        e.setModelType(d.getModelType().toDbValue());
        e.setVersion(d.getVersion());
        e.setFramework(d.getFramework());
        e.setDescription(d.getDescription());
        e.setArtifactUri(d.getArtifactUri());
        e.setArtifactHash(d.getArtifactHash());
        e.setConfiguration(CollectionUtils.mutableMap(d.getConfiguration()));
        e.setMetrics(CollectionUtils.mutableMap(d.getMetrics()));
        e.setActive(d.isActive());
        e.setCreatedBy(d.getCreatedByUserId());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }
}
