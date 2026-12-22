package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateInstitutionCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateInstitutionUseCaseImpl implements UpdateInstitutionUseCase {

    private final InstitutionRepository institutionRepository;

    public UpdateInstitutionUseCaseImpl(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public Institution execute(UpdateInstitutionCommand command) {
        Institution existing = institutionRepository.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + command.id()));
        Institution updated = existing.updateDetails(
                command.name(), command.code(), command.campus(), command.country(), command.city());
        institutionRepository.findByNameIgnoreCase(updated.getName())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("INSTITUTION_NAME_EXISTS", "Institution name already exists: " + updated.getName());
                });
        if (updated.getCode() != null) {
            institutionRepository.findByCode(updated.getCode())
                    .filter(other -> !other.getId().equals(existing.getId()))
                    .ifPresent(other -> {
                        throw new ResourceConflictException("INSTITUTION_CODE_EXISTS", "Institution code already exists: " + updated.getCode());
                    });
        }
        return institutionRepository.save(updated);
    }
}
