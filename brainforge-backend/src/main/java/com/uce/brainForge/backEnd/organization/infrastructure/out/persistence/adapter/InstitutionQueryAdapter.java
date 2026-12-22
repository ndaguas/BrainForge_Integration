package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;
import com.uce.brainForge.backEnd.organization.application.query.port.out.InstitutionReadPort;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.InstitutionEntity;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository.InstitutionJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class InstitutionQueryAdapter implements InstitutionReadPort {

    private final InstitutionJpaRepository readJpaRepository;

    public InstitutionQueryAdapter(InstitutionJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<InstitutionView> findById(UUID id) {
        return readJpaRepository.findById(id).map(this::toView);
    }

    @Override
    public boolean existsById(UUID id) {
        return readJpaRepository.existsById(id);
    }

    @Override
    public PageResult<InstitutionView> findAll(Boolean activeOnly, PageQuery pageQuery) {
        PageRequest pageable = PageRequest.of(pageQuery.page(), pageQuery.size());
        Page<InstitutionEntity> page = Boolean.TRUE.equals(activeOnly)
                ? readJpaRepository.findByIsActiveTrueOrderByNameAsc(pageable)
                : readJpaRepository.findAllByOrderByNameAsc(pageable);
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private InstitutionView toView(InstitutionEntity e) {
        return new InstitutionView(
                e.getId(), e.getName(), e.getCode(), e.getCampus(),
                e.getCountry(), e.getCity(), e.isActive(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
