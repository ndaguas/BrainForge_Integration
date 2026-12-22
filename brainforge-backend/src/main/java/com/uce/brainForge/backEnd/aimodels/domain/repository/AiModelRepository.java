package com.uce.brainForge.backEnd.aimodels.domain.repository;

import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;

import java.util.Optional;
import java.util.UUID;

public interface AiModelRepository {
    AiModel save(AiModel model);

    Optional<AiModel> findById(UUID id);

    Optional<AiModel> findByNameAndVersion(String name, String version);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
