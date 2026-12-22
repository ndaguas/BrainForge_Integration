package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.SelectEvaluationAnswerUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class SelectEvaluationAnswerUseCaseImpl implements SelectEvaluationAnswerUseCase {

    private final EvaluationAttemptRepository attemptRepository;
    private final EvaluationRepository evaluationRepository;
    private final EvaluationAllowedStudentRepository allowedStudentRepository;
    private final EvaluationExternalReferencePort externalRefPort;

    public SelectEvaluationAnswerUseCaseImpl(EvaluationAttemptRepository attemptRepository,
                                             EvaluationRepository evaluationRepository,
                                             EvaluationAllowedStudentRepository allowedStudentRepository,
                                             EvaluationExternalReferencePort externalRefPort) {
        this.attemptRepository = attemptRepository;
        this.evaluationRepository = evaluationRepository;
        this.allowedStudentRepository = allowedStudentRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public EvaluationAttempt execute(UUID attemptId, UUID studentId, String questionKey, Object answer) {
        EvaluationAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                        "Evaluation attempt not found: " + attemptId));
        if (!attempt.getStudentId().equals(studentId)) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "You can only save answers on your own evaluation attempt");
        }
        EvaluationsCommandSupport.validateStudentEligibility(
                evaluationRepository, allowedStudentRepository, externalRefPort,
                attempt.getEvaluationId(), studentId);
        // Saves answer incrementally without revealing correctness; grading occurs upon final submission.
        return attemptRepository.save(attempt.selectAnswer(questionKey, answer));
    }
}
