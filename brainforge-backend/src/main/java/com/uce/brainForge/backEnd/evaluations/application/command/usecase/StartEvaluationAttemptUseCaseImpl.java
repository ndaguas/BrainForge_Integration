package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.StartEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StartEvaluationAttemptUseCaseImpl implements StartEvaluationAttemptUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationQuestionRepository questionRepository;
    private final EvaluationQuestionOptionRepository optionRepository;
    private final EvaluationAllowedStudentRepository allowedStudentRepository;
    private final EvaluationAttemptRepository attemptRepository;
    private final EvaluationExternalReferencePort externalRefPort;

    public StartEvaluationAttemptUseCaseImpl(EvaluationRepository evaluationRepository,
                                             EvaluationQuestionRepository questionRepository,
                                             EvaluationQuestionOptionRepository optionRepository,
                                             EvaluationAllowedStudentRepository allowedStudentRepository,
                                             EvaluationAttemptRepository attemptRepository,
                                             EvaluationExternalReferencePort externalRefPort) {
        this.evaluationRepository = evaluationRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.allowedStudentRepository = allowedStudentRepository;
        this.attemptRepository = attemptRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public EvaluationAttempt execute(UUID evaluationId, UUID studentId, String accessCode, String pinCode) {
        Evaluation evaluation = EvaluationsCommandSupport.validateStudentEligibility(
                evaluationRepository, allowedStudentRepository, externalRefPort, evaluationId, studentId);
        if (!evaluation.matchesAccessCode(accessCode)) {
            throw new ForbiddenException("INVALID_ACCESS_CODE", "Invalid evaluation access code");
        }
        if (!evaluation.matchesPinCode(pinCode)) {
            throw new ForbiddenException("INVALID_PIN_CODE", "Invalid evaluation PIN code");
        }

        var existingPending = attemptRepository.findPendingByEvaluationIdAndStudentId(evaluationId, studentId);
        if (existingPending.isPresent()) {
            return existingPending.get();
        }

        EvaluationsCommandSupport.ensureWithinMaxAttempts(attemptRepository, evaluation, studentId);
        int nextAttemptNumber = attemptRepository.findMaxAttemptNumber(evaluationId, studentId) + 1;
        List<Map<String, Object>> snapshot = EvaluationsCommandSupport.buildQuestionSnapshot(
                evaluation, questionRepository, optionRepository);

        EvaluationAttempt started = EvaluationAttempt.startPending(
                evaluationId, studentId, nextAttemptNumber,
                evaluation.getDurationMinutes(), evaluation.getClosingDate(), snapshot
        );
        return attemptRepository.save(started);
    }
}
