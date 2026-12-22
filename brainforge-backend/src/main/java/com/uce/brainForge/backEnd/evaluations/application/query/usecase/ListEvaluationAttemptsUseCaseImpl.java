package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListEvaluationAttemptsUseCaseImpl implements ListEvaluationAttemptsUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListEvaluationAttemptsUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public List<EvaluationAttemptView> execute(UUID evaluationId) {
        EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, evaluationId);
        return evaluationReadPort.findAttemptsByEvaluationId(evaluationId);
    }
}
