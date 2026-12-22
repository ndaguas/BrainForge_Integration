package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetEvaluationByIdUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetEvaluationByIdUseCaseImpl implements GetEvaluationByIdUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public GetEvaluationByIdUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public EvaluationView execute(UUID id) {
        return EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, id);
    }
}
