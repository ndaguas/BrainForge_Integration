package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptQuestionsView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.LoadEvaluationAttemptQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Transactional(readOnly = true)
public class LoadEvaluationAttemptQuestionsUseCaseImpl implements LoadEvaluationAttemptQuestionsUseCase {

    private final EvaluationReadPort evaluationReadPort;
    private final EvaluationAccessCheckReadPort accessCheckReadPort;

    public LoadEvaluationAttemptQuestionsUseCaseImpl(EvaluationReadPort evaluationReadPort,
                                                     EvaluationAccessCheckReadPort accessCheckReadPort) {
        this.evaluationReadPort = evaluationReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public EvaluationAttemptQuestionsView execute(UUID attemptId, UUID studentId) {
        EvaluationAttemptView attempt = evaluationReadPort.findAttemptById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                        "Evaluation attempt not found: " + attemptId));
        if (!attempt.studentId().equals(studentId)) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "You can only load questions for your own attempt");
        }
        EvaluationView evaluation = EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, attempt.evaluationId());
        EvaluationsQuerySupport.validateStudentCanView(evaluationReadPort, accessCheckReadPort, evaluation, studentId);

        List<Map<String, Object>> sourceQuestions = (attempt.questionSnapshot() != null && !attempt.questionSnapshot().isEmpty())
                ? attempt.questionSnapshot()
                : evaluation.questions();

        return new EvaluationAttemptQuestionsView(
                attempt.id(),
                evaluation.id(),
                evaluation.title(),
                evaluation.instructions(),
                evaluation.durationMinutes(),
                attempt.deadlineAt(),
                EvaluationsQuerySupport.sanitizeQuestions(sourceQuestions),
                attempt.answers() != null ? attempt.answers() : Map.of()
        );
    }
}
