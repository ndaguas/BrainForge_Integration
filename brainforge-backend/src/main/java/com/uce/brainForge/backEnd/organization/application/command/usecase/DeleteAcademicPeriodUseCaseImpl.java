package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.domain.repository.AcademicPeriodRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteAcademicPeriodUseCaseImpl implements DeleteAcademicPeriodUseCase {

    private final AcademicPeriodRepository academicPeriodRepository;

    public DeleteAcademicPeriodUseCaseImpl(AcademicPeriodRepository academicPeriodRepository) {
        this.academicPeriodRepository = academicPeriodRepository;
    }

    @Override
    @Transactional
    public void execute(UUID id) {
        if (!academicPeriodRepository.existsById(id)) {
            throw new ResourceNotFoundException("ACADEMIC_PERIOD_NOT_FOUND", "Academic period not found: " + id);
        }
        academicPeriodRepository.deleteById(id);
    }
}
