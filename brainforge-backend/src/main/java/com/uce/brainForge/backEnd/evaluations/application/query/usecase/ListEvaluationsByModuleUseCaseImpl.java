package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationsByModuleUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListEvaluationsByModuleUseCaseImpl implements ListEvaluationsByModuleUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListEvaluationsByModuleUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public List<EvaluationView> execute(UUID moduleId) {
        return evaluationReadPort.findEvaluationsByModuleId(moduleId);
    }
}
