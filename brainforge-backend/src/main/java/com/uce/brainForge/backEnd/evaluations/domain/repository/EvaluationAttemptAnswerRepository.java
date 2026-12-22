package com.uce.brainForge.backEnd.evaluations.domain.repository;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttemptAnswer;

import java.util.List;
import java.util.UUID;

public interface EvaluationAttemptAnswerRepository {
    List<EvaluationAttemptAnswer> saveAll(List<EvaluationAttemptAnswer> answers);

    List<EvaluationAttemptAnswer> findByAttemptId(UUID attemptId);
}
