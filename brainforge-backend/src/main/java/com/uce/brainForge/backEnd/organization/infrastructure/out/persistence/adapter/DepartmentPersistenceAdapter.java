package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.organization.domain.model.Department;
import com.uce.brainForge.backEnd.organization.domain.repository.DepartmentRepository;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.mapper.OrganizationPersistenceMapper;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository.DepartmentJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DepartmentPersistenceAdapter implements DepartmentRepository {

    private final DepartmentJpaRepository jpaRepository;

    public DepartmentPersistenceAdapter(DepartmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Department save(Department department) {
        return OrganizationPersistenceMapper.toDomain(jpaRepository.save(OrganizationPersistenceMapper.toEntity(department)));
    }

    @Override
    public Optional<Department> findById(UUID id) {
        return jpaRepository.findById(id).map(OrganizationPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Department> findByInstitutionIdAndNameIgnoreCase(UUID institutionId, String name) {
        return jpaRepository.findByInstitutionIdAndNameIgnoreCase(institutionId, name)
                .map(OrganizationPersistenceMapper::toDomain);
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
