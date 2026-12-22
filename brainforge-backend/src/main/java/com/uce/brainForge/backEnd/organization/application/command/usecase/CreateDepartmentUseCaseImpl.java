package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.dto.CreateDepartmentCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.Department;
import com.uce.brainForge.backEnd.organization.domain.repository.DepartmentRepository;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateDepartmentUseCaseImpl implements CreateDepartmentUseCase {

    private final DepartmentRepository departmentRepository;
    private final InstitutionRepository institutionRepository;

    public CreateDepartmentUseCaseImpl(DepartmentRepository departmentRepository,
                                       InstitutionRepository institutionRepository) {
        this.departmentRepository = departmentRepository;
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public Department execute(CreateDepartmentCommand command) {
        Department candidate = Department.createNew(
                command.institutionId(), command.name(), command.code(), command.responsible());
        if (!institutionRepository.existsById(candidate.getInstitutionId())) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + candidate.getInstitutionId());
        }
        departmentRepository.findByInstitutionIdAndNameIgnoreCase(candidate.getInstitutionId(), candidate.getName())
                .ifPresent(existing -> {
                    throw new ResourceConflictException("DEPARTMENT_NAME_EXISTS",
                            "Department already exists in this institution: " + candidate.getName());
                });
        return departmentRepository.save(candidate);
    }
}
