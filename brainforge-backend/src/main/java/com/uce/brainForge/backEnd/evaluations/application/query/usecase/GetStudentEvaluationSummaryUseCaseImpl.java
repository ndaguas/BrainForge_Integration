package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationSummaryView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetStudentEvaluationSummaryUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Transactional(readOnly = true)
public class GetStudentEvaluationSummaryUseCaseImpl implements GetStudentEvaluationSummaryUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public GetStudentEvaluationSummaryUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public StudentEvaluationSummaryView execute(UUID evaluationId, UUID studentId, AuthenticatedUser requester) {
        EvaluationsQuerySupport.ensureSelfOrStaff(studentId, requester);
        EvaluationView eval = EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, evaluationId);
        List<EvaluationAttemptView> attempts = evaluationReadPort.findAttemptsByEvaluationAndStudent(evaluationId, studentId);

        List<BigDecimal> scored = attempts.stream()
                .map(EvaluationAttemptView::score)
                .filter(Objects::nonNull)
                .toList();

        BigDecimal bestScore = scored.stream().max(Comparator.naturalOrder()).orElse(null);
        BigDecimal averageScore = null;
        if (!scored.isEmpty()) {
            BigDecimal sum = scored.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            averageScore = sum.divide(BigDecimal.valueOf(scored.size()), 2, RoundingMode.HALF_UP);
        }
        boolean passed = bestScore != null && eval.passingScore() != null
                && bestScore.compareTo(eval.passingScore()) >= 0;

        return new StudentEvaluationSummaryView(
                evaluationId, studentId, attempts.size(), eval.maxAttempts(),
                bestScore, averageScore, passed, attempts
        );
    }
}
