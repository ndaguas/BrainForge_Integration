package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.domain.repository.DepartmentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteDepartmentUseCaseImpl implements DeleteDepartmentUseCase {

    private final DepartmentRepository departmentRepository;

    public DeleteDepartmentUseCaseImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public void execute(UUID id) {
        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + id);
        }
        departmentRepository.deleteById(id);
    }
}
