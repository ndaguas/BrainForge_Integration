package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListStudentEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentEvaluationAttemptsUseCaseImpl implements ListStudentEvaluationAttemptsUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ListStudentEvaluationAttemptsUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public List<EvaluationAttemptView> execute(UUID evaluationId, UUID studentId, AuthenticatedUser requester) {
        EvaluationsQuerySupport.ensureSelfOrStaff(studentId, requester);
        return evaluationReadPort.findAttemptsByEvaluationAndStudent(evaluationId, studentId);
    }
}
