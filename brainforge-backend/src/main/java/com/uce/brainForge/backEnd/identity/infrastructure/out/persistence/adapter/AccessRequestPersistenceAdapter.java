package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;
import com.uce.brainForge.backEnd.identity.domain.repository.AccessRequestRepository;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.mapper.IdentityPersistenceMapper;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.AccessRequestJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AccessRequestPersistenceAdapter implements AccessRequestRepository {

    private final AccessRequestJpaRepository jpaRepository;

    public AccessRequestPersistenceAdapter(AccessRequestJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AccessRequest save(AccessRequest accessRequest) {
        return IdentityPersistenceMapper.toDomain(jpaRepository.save(IdentityPersistenceMapper.toEntity(accessRequest)));
    }

    @Override
    public Optional<AccessRequest> findById(UUID id) {
        return jpaRepository.findById(id).map(IdentityPersistenceMapper::toDomain);
    }

    @Override
    public Optional<AccessRequest> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId).map(IdentityPersistenceMapper::toDomain);
    }
}
