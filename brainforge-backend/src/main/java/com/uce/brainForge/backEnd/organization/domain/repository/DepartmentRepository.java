package com.uce.brainForge.backEnd.organization.domain.repository;

import com.uce.brainForge.backEnd.organization.domain.model.Department;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository {
    Department save(Department department);

    Optional<Department> findById(UUID id);

    Optional<Department> findByInstitutionIdAndNameIgnoreCase(UUID institutionId, String name);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
