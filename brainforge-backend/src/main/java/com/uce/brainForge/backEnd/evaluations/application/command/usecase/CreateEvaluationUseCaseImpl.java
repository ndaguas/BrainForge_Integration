package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.CreateEvaluationCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.CreateEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateEvaluationUseCaseImpl implements CreateEvaluationUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationExternalReferencePort externalRefPort;

    public CreateEvaluationUseCaseImpl(EvaluationRepository evaluationRepository,
                                       EvaluationExternalReferencePort externalRefPort) {
        this.evaluationRepository = evaluationRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public Evaluation execute(CreateEvaluationCommand command) {
        if (!externalRefPort.moduleExists(command.moduleId())) {
            throw new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + command.moduleId());
        }
        Evaluation candidate = Evaluation.createNew(
                command.moduleId(), command.title(), command.instructions(), command.questions(),
                command.passingScore(), command.lockLabels(), command.createdByUserId(),
                command.maxAttempts(), command.durationMinutes(), command.code(),
                command.accessCode(), command.requireAccessCode(), command.pinCode(), command.closingDate()
        );
        if (candidate.getCode() != null) {
            evaluationRepository.findByCode(candidate.getCode()).ifPresent(existing -> {
                throw new ResourceConflictException("EVALUATION_CODE_EXISTS",
                        "Evaluation code already exists: " + candidate.getCode());
            });
        }
        return evaluationRepository.save(candidate);
    }
}
