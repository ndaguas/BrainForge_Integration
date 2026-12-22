package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListStudentEvaluationsByModuleUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentEvaluationsByModuleUseCaseImpl implements ListStudentEvaluationsByModuleUseCase {

    private final EvaluationReadPort evaluationReadPort;
    private final EvaluationAccessCheckReadPort accessCheckReadPort;

    public ListStudentEvaluationsByModuleUseCaseImpl(EvaluationReadPort evaluationReadPort,
                                                     EvaluationAccessCheckReadPort accessCheckReadPort) {
        this.evaluationReadPort = evaluationReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public List<StudentEvaluationView> execute(UUID moduleId, UUID studentId) {
        if (!accessCheckReadPort.isModuleEnabledForStudent(moduleId, studentId)) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }
        return evaluationReadPort.findEvaluationsByModuleId(moduleId).stream()
                .filter(EvaluationView::active)
                .filter(eval -> EvaluationsQuerySupport.isStudentAllowedForEvaluation(evaluationReadPort, eval.id(), studentId))
                .map(EvaluationsQuerySupport::toSanitizedStudentView)
                .toList();
    }
}
