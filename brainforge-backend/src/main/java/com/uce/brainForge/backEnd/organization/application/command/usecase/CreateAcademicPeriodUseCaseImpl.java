package com.uce.brainForge.backEnd.organization.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.command.dto.CreateAcademicPeriodCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;
import com.uce.brainForge.backEnd.organization.domain.repository.AcademicPeriodRepository;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateAcademicPeriodUseCaseImpl implements CreateAcademicPeriodUseCase {

    private final AcademicPeriodRepository academicPeriodRepository;
    private final InstitutionRepository institutionRepository;

    public CreateAcademicPeriodUseCaseImpl(AcademicPeriodRepository academicPeriodRepository,
                                           InstitutionRepository institutionRepository) {
        this.academicPeriodRepository = academicPeriodRepository;
        this.institutionRepository = institutionRepository;
    }

    @Override
    @Transactional
    public AcademicPeriod execute(CreateAcademicPeriodCommand command) {
        AcademicPeriod candidate = AcademicPeriod.createNew(
                command.institutionId(), command.code(), command.name(),
                command.startDate(), command.endDate(), command.visible());
        if (candidate.getInstitutionId() != null && !institutionRepository.existsById(candidate.getInstitutionId())) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + candidate.getInstitutionId());
        }
        academicPeriodRepository.findByCode(candidate.getCode()).ifPresent(existing -> {
            throw new ResourceConflictException("ACADEMIC_PERIOD_CODE_EXISTS", "Academic period code already exists: " + candidate.getCode());
        });
        return academicPeriodRepository.save(candidate);
    }
}
