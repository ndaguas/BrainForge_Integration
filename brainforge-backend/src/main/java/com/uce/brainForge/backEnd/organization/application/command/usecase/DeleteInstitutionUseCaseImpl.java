package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteInstitutionUseCaseImpl implements DeleteInstitutionUseCase {

    private final InstitutionRepository institutionRepository;

    public DeleteInstitutionUseCaseImpl(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public void execute(UUID id) {
        if (!institutionRepository.existsById(id)) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + id);
        }
        institutionRepository.deleteById(id);
    }
}
