package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;
import com.uce.brainForge.backEnd.organization.domain.repository.AcademicPeriodRepository;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.mapper.OrganizationPersistenceMapper;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository.AcademicPeriodJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AcademicPeriodPersistenceAdapter implements AcademicPeriodRepository {

    private final AcademicPeriodJpaRepository jpaRepository;

    public AcademicPeriodPersistenceAdapter(AcademicPeriodJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AcademicPeriod save(AcademicPeriod academicPeriod) {
        return OrganizationPersistenceMapper.toDomain(jpaRepository.save(OrganizationPersistenceMapper.toEntity(academicPeriod)));
    }

    @Override
    public Optional<AcademicPeriod> findById(UUID id) {
        return jpaRepository.findById(id).map(OrganizationPersistenceMapper::toDomain);
    }

    @Override
    public Optional<AcademicPeriod> findByCode(String code) {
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
