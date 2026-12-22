package com.uce.brainForge.backEnd.evaluations.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAllowedStudentView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptAnswerView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationReadPort {
    Optional<EvaluationView> findEvaluationById(UUID id);

    Optional<EvaluationView> findEvaluationByCode(String code);

    List<EvaluationView> findEvaluationsByModuleId(UUID moduleId);

    PageResult<EvaluationView> findEvaluationsFiltered(UUID moduleId, UUID courseId, Boolean active, String query, PageQuery pageQuery);

    List<EvaluationQuestionView> findQuestionsByEvaluation(UUID evaluationId, Integer revision);

    List<EvaluationAllowedStudentView> findAllowedStudents(UUID evaluationId);

    long countAllowedStudents(UUID evaluationId);

    boolean isStudentAllowed(UUID evaluationId, UUID studentId);

    Optional<EvaluationAttemptView> findAttemptById(UUID attemptId);

    List<EvaluationAttemptView> findAttemptsByEvaluationId(UUID evaluationId);

    List<EvaluationAttemptView> findAttemptsByEvaluationAndStudent(UUID evaluationId, UUID studentId);

    PageResult<EvaluationAttemptView> findAttemptsFiltered(UUID evaluationId, UUID courseId, UUID studentId, String status, PageQuery pageQuery);

    List<EvaluationAttemptAnswerView> findAttemptAnswers(UUID attemptId);
}
