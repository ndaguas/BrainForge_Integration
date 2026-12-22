package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.organization.domain.model.Institution;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.mapper.OrganizationPersistenceMapper;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository.InstitutionJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class InstitutionPersistenceAdapter implements InstitutionRepository {

    private final InstitutionJpaRepository jpaRepository;

    public InstitutionPersistenceAdapter(InstitutionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Institution save(Institution institution) {
        return OrganizationPersistenceMapper.toDomain(jpaRepository.save(OrganizationPersistenceMapper.toEntity(institution)));
    }

    @Override
    public Optional<Institution> findById(UUID id) {
        return jpaRepository.findById(id).map(OrganizationPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Institution> findByNameIgnoreCase(String name) {
        return jpaRepository.findByNameIgnoreCase(name).map(OrganizationPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Institution> findByCode(String code) {
        return jpaRepository.findByCode(code).map(OrganizationPersistenceMapper::toDomain);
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
