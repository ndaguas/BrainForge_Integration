package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.AddEvaluationAllowedStudentsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAllowedStudent;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

public class AddEvaluationAllowedStudentsUseCaseImpl implements AddEvaluationAllowedStudentsUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationAllowedStudentRepository allowedStudentRepository;
    private final EvaluationExternalReferencePort externalRefPort;

    public AddEvaluationAllowedStudentsUseCaseImpl(EvaluationRepository evaluationRepository,
                                                   EvaluationAllowedStudentRepository allowedStudentRepository,
                                                   EvaluationExternalReferencePort externalRefPort) {
        this.evaluationRepository = evaluationRepository;
        this.allowedStudentRepository = allowedStudentRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public List<EvaluationAllowedStudent> execute(UUID evaluationId, List<UUID> studentIds) {
        if (!evaluationRepository.existsById(evaluationId)) {
            throw new ResourceNotFoundException("EVALUATION_NOT_FOUND", "Evaluation not found: " + evaluationId);
        }
        if (studentIds == null || studentIds.isEmpty()) {
            throw new BusinessRuleException("STUDENT_IDS_REQUIRED", "At least one studentId is required");
        }
        List<EvaluationAllowedStudent> toSave = new ArrayList<>();
        for (UUID studentId : new LinkedHashSet<>(studentIds)) {
            if (!externalRefPort.userExists(studentId)) {
                throw new ResourceNotFoundException("USER_NOT_FOUND", "Student not found: " + studentId);
            }
            if (!allowedStudentRepository.existsByEvaluationIdAndStudentId(evaluationId, studentId)) {
                toSave.add(EvaluationAllowedStudent.create(evaluationId, studentId));
            }
        }
        return toSave.isEmpty() ? List.of() : allowedStudentRepository.saveAll(toSave);
    }
}
