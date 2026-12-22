package com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;
import com.uce.brainForge.backEnd.aimodels.application.query.port.out.AiModelReadPort;
import com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.entity.AiModelEntity;
import com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.repository.AiModelJpaRepository;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AiModelQueryAdapter implements AiModelReadPort {

    private final AiModelJpaRepository readJpaRepository;

    public AiModelQueryAdapter(AiModelJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<AiModelView> findById(UUID id) {
        return readJpaRepository.findById(id).map(this::toView);
    }

    @Override
    public boolean existsById(UUID id) {
        return readJpaRepository.existsById(id);
    }

    @Override
    public PageResult<AiModelView> findFiltered(String modelType, Boolean activeOnly, PageQuery pageQuery) {
        Page<AiModelEntity> page = readJpaRepository.findFiltered(
                modelType, activeOnly, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private AiModelView toView(AiModelEntity e) {
        return new AiModelView(
                e.getId(), e.getName(), e.getModelType(), e.getVersion(),
                e.getFramework(), e.getDescription(), e.getArtifactUri(), e.getArtifactHash(),
                CollectionUtils.unmodifiableMap(e.getConfiguration()),
                CollectionUtils.unmodifiableMap(e.getMetrics()),
                e.isActive(), e.getCreatedBy(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
