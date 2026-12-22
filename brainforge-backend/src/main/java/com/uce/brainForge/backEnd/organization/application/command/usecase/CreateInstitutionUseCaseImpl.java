package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.organization.application.command.dto.CreateInstitutionCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateInstitutionUseCaseImpl implements CreateInstitutionUseCase {

    private final InstitutionRepository institutionRepository;

    public CreateInstitutionUseCaseImpl(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public Institution execute(CreateInstitutionCommand command) {
        Institution candidate = Institution.createNew(
                command.name(), command.code(), command.campus(), command.country(), command.city());
        institutionRepository.findByNameIgnoreCase(candidate.getName()).ifPresent(existing -> {
            throw new ResourceConflictException("INSTITUTION_NAME_EXISTS", "Institution name already exists: " + candidate.getName());
        });
        if (candidate.getCode() != null) {
            institutionRepository.findByCode(candidate.getCode()).ifPresent(existing -> {
                throw new ResourceConflictException("INSTITUTION_CODE_EXISTS", "Institution code already exists: " + candidate.getCode());
            });
        }
        return institutionRepository.save(candidate);
    }
}
