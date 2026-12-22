package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeAcademicPeriodFlagsUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;
import com.uce.brainForge.backEnd.organization.domain.repository.AcademicPeriodRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ChangeAcademicPeriodFlagsUseCaseImpl implements ChangeAcademicPeriodFlagsUseCase {

    private final AcademicPeriodRepository academicPeriodRepository;

    public ChangeAcademicPeriodFlagsUseCaseImpl(AcademicPeriodRepository academicPeriodRepository) {
        this.academicPeriodRepository = academicPeriodRepository;
    }

    @Override
    @Transactional
    public AcademicPeriod execute(UUID id, Boolean visible, Boolean active) {
        AcademicPeriod existing = academicPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ACADEMIC_PERIOD_NOT_FOUND", "Academic period not found: " + id));
        return academicPeriodRepository.save(existing.changeFlags(visible, active));
    }
}
