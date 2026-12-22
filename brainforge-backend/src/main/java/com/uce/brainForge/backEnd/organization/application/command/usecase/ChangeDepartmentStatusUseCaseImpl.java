package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeDepartmentStatusUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.Department;
import com.uce.brainForge.backEnd.organization.domain.repository.DepartmentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ChangeDepartmentStatusUseCaseImpl implements ChangeDepartmentStatusUseCase {

    private final DepartmentRepository departmentRepository;

    public ChangeDepartmentStatusUseCaseImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public Department execute(UUID id, boolean active) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + id));
        return departmentRepository.save(existing.changeStatus(active));
    }
}
