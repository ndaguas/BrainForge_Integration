package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListEvaluationQuestionsUseCaseImpl implements ListEvaluationQuestionsUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListEvaluationQuestionsUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public List<EvaluationQuestionView> execute(UUID evaluationId, Integer revision) {
        EvaluationView eval = EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, evaluationId);
        int targetRevision = revision != null ? revision : eval.revision();
        return evaluationReadPort.findQuestionsByEvaluation(evaluationId, targetRevision);
    }
}
