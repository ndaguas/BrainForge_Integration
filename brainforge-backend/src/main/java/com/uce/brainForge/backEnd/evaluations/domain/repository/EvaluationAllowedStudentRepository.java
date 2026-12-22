package com.uce.brainForge.backEnd.evaluations.domain.repository;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAllowedStudent;

import java.util.List;
import java.util.UUID;

public interface EvaluationAllowedStudentRepository {
    EvaluationAllowedStudent save(EvaluationAllowedStudent allowedStudent);

    List<EvaluationAllowedStudent> saveAll(List<EvaluationAllowedStudent> allowedStudents);

    boolean existsByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId);

    long countByEvaluationId(UUID evaluationId);

    void deleteByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId);
}
