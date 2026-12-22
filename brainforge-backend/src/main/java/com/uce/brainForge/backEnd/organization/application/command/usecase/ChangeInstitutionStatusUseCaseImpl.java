package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeInstitutionStatusUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ChangeInstitutionStatusUseCaseImpl implements ChangeInstitutionStatusUseCase {

    private final InstitutionRepository institutionRepository;

    public ChangeInstitutionStatusUseCaseImpl(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public Institution execute(UUID id, boolean active) {
        Institution existing = institutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + id));
        return institutionRepository.save(existing.changeStatus(active));
    }
}
