package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationsFilteredUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ListEvaluationsFilteredUseCaseImpl implements ListEvaluationsFilteredUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListEvaluationsFilteredUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public PageResult<EvaluationView> execute(UUID moduleId, UUID courseId, Boolean active, String query, PageQuery pageQuery) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        return evaluationReadPort.findEvaluationsFiltered(moduleId, courseId, active, normalized, pageQuery);
    }
}
