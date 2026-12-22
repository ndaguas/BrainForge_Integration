package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;
import com.uce.brainForge.backEnd.organization.application.query.port.out.DepartmentReadPort;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.DepartmentEntity;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository.DepartmentJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DepartmentQueryAdapter implements DepartmentReadPort {

    private final DepartmentJpaRepository readJpaRepository;

    public DepartmentQueryAdapter(DepartmentJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<DepartmentView> findById(UUID id) {
        return readJpaRepository.findById(id).map(this::toView);
    }

    @Override
    public boolean existsById(UUID id) {
        return readJpaRepository.existsById(id);
    }

    @Override
    public PageResult<DepartmentView> findAll(UUID institutionId, Boolean activeOnly, PageQuery pageQuery) {
        Page<DepartmentEntity> page = readJpaRepository.findFiltered(
                institutionId, activeOnly, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private DepartmentView toView(DepartmentEntity e) {
        return new DepartmentView(
                e.getId(), e.getInstitutionId(), e.getName(), e.getCode(),
                e.getResponsible(), e.isActive(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
