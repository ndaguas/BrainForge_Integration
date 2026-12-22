package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.AcademicPeriodView;
import com.uce.brainForge.backEnd.organization.application.query.port.out.AcademicPeriodReadPort;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.AcademicPeriodEntity;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository.AcademicPeriodJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AcademicPeriodQueryAdapter implements AcademicPeriodReadPort {

    private final AcademicPeriodJpaRepository readJpaRepository;

    public AcademicPeriodQueryAdapter(AcademicPeriodJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<AcademicPeriodView> findById(UUID id) {
        return readJpaRepository.findById(id).map(this::toView);
    }

    @Override
    public boolean existsById(UUID id) {
        return readJpaRepository.existsById(id);
    }

    @Override
    public PageResult<AcademicPeriodView> findAll(UUID institutionId,
                                                  Boolean activeOnly,
                                                  Boolean visibleOnly,
                                                  PageQuery pageQuery) {
        Page<AcademicPeriodEntity> page = readJpaRepository.findFiltered(
                institutionId, activeOnly, visibleOnly, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private AcademicPeriodView toView(AcademicPeriodEntity e) {
        return new AcademicPeriodView(
                e.getId(), e.getInstitutionId(), e.getCode(), e.getName(),
                e.getStartDate(), e.getEndDate(), e.isVisible(), e.isActive(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
