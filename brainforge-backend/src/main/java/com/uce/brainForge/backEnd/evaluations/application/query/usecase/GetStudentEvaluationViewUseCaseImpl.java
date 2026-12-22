package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetStudentEvaluationViewUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetStudentEvaluationViewUseCaseImpl implements GetStudentEvaluationViewUseCase {

    private final EvaluationReadPort evaluationReadPort;
    private final EvaluationAccessCheckReadPort accessCheckReadPort;

    public GetStudentEvaluationViewUseCaseImpl(EvaluationReadPort evaluationReadPort,
                                               EvaluationAccessCheckReadPort accessCheckReadPort) {
        this.evaluationReadPort = evaluationReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public StudentEvaluationView execute(UUID id, UUID studentId) {
        EvaluationView eval = EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, id);
        EvaluationsQuerySupport.validateStudentCanView(evaluationReadPort, accessCheckReadPort, eval, studentId);
        return EvaluationsQuerySupport.toSanitizedStudentView(eval);
    }
}
