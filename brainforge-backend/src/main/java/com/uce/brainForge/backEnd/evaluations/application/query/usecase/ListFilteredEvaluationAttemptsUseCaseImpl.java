package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListFilteredEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListFilteredEvaluationAttemptsUseCaseImpl implements ListFilteredEvaluationAttemptsUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListFilteredEvaluationAttemptsUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public PageResult<EvaluationAttemptView> execute(UUID evaluationId, UUID courseId, UUID studentId, String status, PageQuery pageQuery) {
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim().toLowerCase(Locale.ROOT) : null;
        return evaluationReadPort.findAttemptsFiltered(evaluationId, courseId, studentId, normalizedStatus, pageQuery);
    }
}
