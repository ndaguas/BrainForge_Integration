package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionView;

import java.util.List;
import java.util.UUID;

public interface ListEvaluationQuestionsUseCase {
    List<EvaluationQuestionView> execute(UUID evaluationId, Integer revision);
}
