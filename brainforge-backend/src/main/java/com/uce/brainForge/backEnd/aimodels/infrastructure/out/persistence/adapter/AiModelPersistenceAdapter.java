package com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.mapper.AiModelPersistenceMapper;
import com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.repository.AiModelJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AiModelPersistenceAdapter implements AiModelRepository {

    private final AiModelJpaRepository jpaRepository;

    public AiModelPersistenceAdapter(AiModelJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AiModel save(AiModel model) {
        return AiModelPersistenceMapper.toDomain(jpaRepository.save(AiModelPersistenceMapper.toEntity(model)));
    }

    @Override
    public Optional<AiModel> findById(UUID id) {
        return jpaRepository.findById(id).map(AiModelPersistenceMapper::toDomain);
    }

    @Override
    public Optional<AiModel> findByNameAndVersion(String name, String version) {
        return jpaRepository.findByNameAndVersion(name, version).map(AiModelPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
