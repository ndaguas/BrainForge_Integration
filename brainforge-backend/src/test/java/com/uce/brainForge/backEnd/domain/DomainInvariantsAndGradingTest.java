package com.uce.brainForge.backEnd.domain;

import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModelType;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAllowedStudentView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptAnswerView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationSummaryView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.GetStudentEvaluationSummaryUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.GetStudentEvaluationViewUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;
import com.uce.brainForge.backEnd.learning.domain.model.ProgressStatus;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainInvariantsAndGradingTest {

    @Test
    void academicPeriodEnforcesEndDateOnOrAfterStartDate() {
        assertThrows(BusinessRuleException.class, () -> AcademicPeriod.createNew(
                null, "2026-A", "Period A", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 5, 1), true));
    }

    @Test
    void aiModelSupportsNullJsonbValuesWithoutNpe() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("threshold", 0.75);
        config.put("optionalParam", null);

        AiModel model = AiModel.createNew(
                "Detector", AiModelType.DETECTION, "1.0.0", "PyTorch",
                null, null, null, config, null, UUID.randomUUID());

        assertTrue(model.getConfiguration().containsKey("optionalParam"));
        assertNull(model.getConfiguration().get("optionalParam"));
    }

    @Test
    void moduleAccessAndPracticeAccessClearDisabledAtWhenReGranted() {
        UUID moduleId = UUID.randomUUID();
        UUID practiceId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID professorId = UUID.randomUUID();
        OffsetDateTime future = OffsetDateTime.now(ZoneOffset.UTC).plusDays(7);

        ModuleAccess ma = ModuleAccess.createGranted(moduleId, studentId, professorId, future, "initial");
        assertTrue(ma.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)));
        ModuleAccess maRevoked = ma.revoke(professorId, "revoked");
        assertFalse(maRevoked.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)));
        ModuleAccess maRegranted = maRevoked.grant(professorId, future, "regranted");
        assertNull(maRegranted.getDisabledAt(), "Re-granting must clear disabledAt to satisfy SQL ck_module_access_dates");
        assertTrue(maRegranted.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)));

        PracticeAccess pa = PracticeAccess.createGranted(practiceId, studentId, professorId, future, "initial");
        PracticeAccess paRevoked = pa.revoke(professorId, "revoked");
        assertFalse(paRevoked.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)));
        PracticeAccess paRegranted = paRevoked.grant(professorId, future, "regranted");
        assertNull(paRegranted.getDisabledAt(), "Re-granting must clear disabledAt to satisfy SQL ck_practice_access_dates");
        assertTrue(paRegranted.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)));
    }

    @Test
    void userProgressValidatesPercentageAndSyncsCompletionStatus() {
        UUID studentId = UUID.randomUUID();
        UUID activityId = UUID.randomUUID();

        assertThrows(BusinessRuleException.class,
                () -> UserProgress.createNew(studentId, activityId, BigDecimal.valueOf(120), null));

        UserProgress started = UserProgress.createNew(studentId, activityId, BigDecimal.ZERO, null);
        assertEquals(ProgressStatus.NOT_STARTED, started.getStatus());

        UserProgress completed = started.updateProgress(BigDecimal.valueOf(100), null);
        assertEquals(ProgressStatus.COMPLETED, completed.getStatus());
        assertEquals(new BigDecimal("100.00"), completed.getProgressPct());
    }

    @Test
    void evaluationDefaultsPassingScoreTo60AndSanitizesSensitiveKeysInStudentView() {
        UUID moduleId = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();
        UUID evalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        Evaluation domainEval = Evaluation.createNew(
                moduleId, "Midterm", "Answer carefully", List.of(),
                null, false, creatorId, 2, 30, "EVAL-1", null, false, null, null);
        assertEquals(new BigDecimal("60.00"), domainEval.getPassingScore());

        Map<String, Object> rawQuestion = new LinkedHashMap<>();
        rawQuestion.put("questionKey", "q_1");
        rawQuestion.put("prompt", "2+2?");
        rawQuestion.put("correctAnswer", "4");
        rawQuestion.put("justification", "Basic arithmetic");
        rawQuestion.put("options", List.of(Map.of("optionKey", "A", "optionText", "4", "isCorrect", true)));

        EvaluationView evalView = new EvaluationView(
                evalId, moduleId, "Midterm", "Answer carefully", List.of(rawQuestion),
                new BigDecimal("60.00"), false, creatorId, true, 2, 30, 1,
                "EVAL-1", "SECRET", false, "9999", null,
                OffsetDateTime.now(ZoneOffset.UTC), OffsetDateTime.now(ZoneOffset.UTC));

        EvaluationAttemptView pendingAttempt = new EvaluationAttemptView(
                UUID.randomUUID(), evalId, studentId, 1, Map.of(), List.of(),
                null, 0, 1, DeliveryStatus.PENDING, null, OffsetDateTime.now(ZoneOffset.UTC), null, null);
        EvaluationAttemptView scoredAttempt = new EvaluationAttemptView(
                UUID.randomUUID(), evalId, studentId, 2, Map.of(), List.of(),
                new BigDecimal("80.00"), 4, 5, DeliveryStatus.SUBMITTED, 120,
                OffsetDateTime.now(ZoneOffset.UTC), null, OffsetDateTime.now(ZoneOffset.UTC));

        EvaluationReadPort stubReadPort = new EvaluationReadPort() {
            @Override public Optional<EvaluationView> findEvaluationById(UUID id) { return Optional.of(evalView); }
            @Override public Optional<EvaluationView> findEvaluationByCode(String code) { return Optional.of(evalView); }
            @Override public List<EvaluationView> findEvaluationsByModuleId(UUID mId) { return List.of(evalView); }
            @Override public PageResult<EvaluationView> findEvaluationsFiltered(UUID mId, UUID cId, Boolean active, String q, PageQuery pq) { return PageResult.of(List.of(evalView), 0, 20, 1); }
            @Override public List<EvaluationQuestionView> findQuestionsByEvaluation(UUID eId, Integer rev) { return List.of(); }
            @Override public List<EvaluationAllowedStudentView> findAllowedStudents(UUID eId) { return List.of(); }
            @Override public long countAllowedStudents(UUID eId) { return 0; }
            @Override public boolean isStudentAllowed(UUID eId, UUID sId) { return true; }
            @Override public Optional<EvaluationAttemptView> findAttemptById(UUID aId) { return Optional.of(scoredAttempt); }
            @Override public List<EvaluationAttemptView> findAttemptsByEvaluationId(UUID eId) { return List.of(pendingAttempt, scoredAttempt); }
            @Override public List<EvaluationAttemptView> findAttemptsByEvaluationAndStudent(UUID eId, UUID sId) { return List.of(pendingAttempt, scoredAttempt); }
            @Override public PageResult<EvaluationAttemptView> findAttemptsFiltered(UUID eId, UUID cId, UUID sId, String status, PageQuery pq) { return PageResult.of(List.of(pendingAttempt, scoredAttempt), 0, 20, 2); }
            @Override public List<EvaluationAttemptAnswerView> findAttemptAnswers(UUID aId) { return List.of(); }
        };
        EvaluationAccessCheckReadPort stubAccess = (mId, sId) -> true;

        GetStudentEvaluationViewUseCaseImpl studentViewUseCase =
                new GetStudentEvaluationViewUseCaseImpl(stubReadPort, stubAccess);
        StudentEvaluationView studentView = studentViewUseCase.execute(evalId, studentId);

        Map<String, Object> sanitizedQ = studentView.questions().get(0);
        assertFalse(sanitizedQ.containsKey("correctAnswer"));
        assertFalse(sanitizedQ.containsKey("justification"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> sanitizedOpts = (List<Map<String, Object>>) sanitizedQ.get("options");
        assertFalse(sanitizedOpts.get(0).containsKey("isCorrect"));

        // Verify summary average ignores unscored/pending attempts (80.00 / 1 = 80.00, NOT 80.00 / 2 = 40.00)
        AuthenticatedUser student = new AuthenticatedUser(studentId, "s@uce.edu.ec", UserRole.STUDENT);
        GetStudentEvaluationSummaryUseCaseImpl summaryUseCase =
                new GetStudentEvaluationSummaryUseCaseImpl(stubReadPort);
        StudentEvaluationSummaryView summary = summaryUseCase.execute(evalId, studentId, student);
        assertEquals(new BigDecimal("80.00"), summary.averageScore());
        assertEquals(new BigDecimal("80.00"), summary.bestScore());
        assertTrue(summary.passed());
    }
}
