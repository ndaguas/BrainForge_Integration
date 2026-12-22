package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAllowedStudentView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationAllowedStudentsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListEvaluationAllowedStudentsUseCaseImpl implements ListEvaluationAllowedStudentsUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListEvaluationAllowedStudentsUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public List<EvaluationAllowedStudentView> execute(UUID evaluationId) {
        EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, evaluationId);
        return evaluationReadPort.findAllowedStudents(evaluationId);
    }
}
