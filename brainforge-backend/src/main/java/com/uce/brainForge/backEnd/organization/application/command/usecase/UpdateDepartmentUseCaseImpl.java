package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateDepartmentCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.Department;
import com.uce.brainForge.backEnd.organization.domain.repository.DepartmentRepository;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class UpdateDepartmentUseCaseImpl implements UpdateDepartmentUseCase {

    private final DepartmentRepository departmentRepository;
    private final InstitutionRepository institutionRepository;

    public UpdateDepartmentUseCaseImpl(DepartmentRepository departmentRepository,
                                       InstitutionRepository institutionRepository) {
        this.departmentRepository = departmentRepository;
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public Department execute(UpdateDepartmentCommand command) {
        Department existing = departmentRepository.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + command.id()));
        UUID targetInstitutionId = command.institutionId() != null ? command.institutionId() : existing.getInstitutionId();
        if (!institutionRepository.existsById(targetInstitutionId)) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + targetInstitutionId);
        }
        Department updated = existing.updateDetails(targetInstitutionId, command.name(), command.code(), command.responsible());
        departmentRepository.findByInstitutionIdAndNameIgnoreCase(updated.getInstitutionId(), updated.getName())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("DEPARTMENT_NAME_EXISTS",
                            "Department already exists in this institution: " + updated.getName());
                });
        return departmentRepository.save(updated);
    }
}
