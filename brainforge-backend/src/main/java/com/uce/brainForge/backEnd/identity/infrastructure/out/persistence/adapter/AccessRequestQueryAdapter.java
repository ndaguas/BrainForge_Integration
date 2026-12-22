package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;
import com.uce.brainForge.backEnd.identity.application.query.port.out.AccessRequestReadPort;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.AccessRequestEntity;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.AccessRequestJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AccessRequestQueryAdapter implements AccessRequestReadPort {

    private final AccessRequestJpaRepository readJpaRepository;

    public AccessRequestQueryAdapter(AccessRequestJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<AccessRequestView> findById(UUID id) {
        return readJpaRepository.findById(id).map(this::toView);
    }

    @Override
    public Optional<AccessRequestView> findByUserId(UUID userId) {
        return readJpaRepository.findByUserId(userId).map(this::toView);
    }

    @Override
    public PageResult<AccessRequestView> findFiltered(String status, UUID institutionId, PageQuery pageQuery) {
        Page<AccessRequestEntity> page = readJpaRepository.findFiltered(
                status, institutionId, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private AccessRequestView toView(AccessRequestEntity e) {
        return new AccessRequestView(
                e.getId(), e.getUserId(), e.getInstitutionId(), e.getDepartmentId(),
                e.getStatus(), e.getTermsAcceptedAt(), e.getDecidedBy(),
                e.getDecidedAt(), e.getDecisionNote(), e.getCreatedAt()
        );
    }
}
