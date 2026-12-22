package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.RemoveEvaluationAllowedStudentUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class RemoveEvaluationAllowedStudentUseCaseImpl implements RemoveEvaluationAllowedStudentUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationAllowedStudentRepository allowedStudentRepository;

    public RemoveEvaluationAllowedStudentUseCaseImpl(EvaluationRepository evaluationRepository,
                                                     EvaluationAllowedStudentRepository allowedStudentRepository) {
        this.evaluationRepository = evaluationRepository;
        this.allowedStudentRepository = allowedStudentRepository;
    }

    @Override
    @Transactional
    public void execute(UUID evaluationId, UUID studentId) {
        if (!evaluationRepository.existsById(evaluationId)) {
            throw new ResourceNotFoundException("EVALUATION_NOT_FOUND", "Evaluation not found: " + evaluationId);
        }
        if (!allowedStudentRepository.existsByEvaluationIdAndStudentId(evaluationId, studentId)) {
            throw new ResourceNotFoundException("ALLOWED_STUDENT_NOT_FOUND", "Student is not in allowed list for this evaluation");
        }
        allowedStudentRepository.deleteByEvaluationIdAndStudentId(evaluationId, studentId);
    }
}
