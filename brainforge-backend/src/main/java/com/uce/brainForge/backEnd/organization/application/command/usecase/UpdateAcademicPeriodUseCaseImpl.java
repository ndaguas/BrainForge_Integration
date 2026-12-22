package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateAcademicPeriodCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;
import com.uce.brainForge.backEnd.organization.domain.repository.AcademicPeriodRepository;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateAcademicPeriodUseCaseImpl implements UpdateAcademicPeriodUseCase {

    private final AcademicPeriodRepository academicPeriodRepository;
    private final InstitutionRepository institutionRepository;

    public UpdateAcademicPeriodUseCaseImpl(AcademicPeriodRepository academicPeriodRepository,
                                           InstitutionRepository institutionRepository) {
        this.academicPeriodRepository = academicPeriodRepository;
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public AcademicPeriod execute(UpdateAcademicPeriodCommand command) {
        AcademicPeriod existing = academicPeriodRepository.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("ACADEMIC_PERIOD_NOT_FOUND", "Academic period not found: " + command.id()));
        if (command.institutionId() != null && !institutionRepository.existsById(command.institutionId())) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + command.institutionId());
        }
        AcademicPeriod updated = existing.updateDetails(
                command.institutionId(), command.code(), command.name(),
                command.startDate(), command.endDate(), command.visible(), command.active());
        academicPeriodRepository.findByCode(updated.getCode())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("ACADEMIC_PERIOD_CODE_EXISTS", "Academic period code already exists: " + updated.getCode());
                });
        return academicPeriodRepository.save(updated);
    }
}
