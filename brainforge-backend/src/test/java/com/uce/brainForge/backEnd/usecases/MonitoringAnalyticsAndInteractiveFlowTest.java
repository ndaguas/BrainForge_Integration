package com.uce.brainForge.backEnd.usecases;

import com.uce.brainForge.backEnd.analytics.infrastructure.out.report.PdfBoxReportGeneratorAdapter;
import com.uce.brainForge.backEnd.analytics.infrastructure.out.report.PoiExcelReportGeneratorAdapter;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.GradeEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.SubmitEvaluationAttemptCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.GradeEvaluationQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.SelectEvaluationAnswerUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.StartEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.SubmitEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAllowedStudent;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttemptAnswer;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptAnswerRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import com.uce.brainForge.backEnd.identity.infrastructure.config.InitialAdminSeeder;
import com.uce.brainForge.backEnd.learning.application.command.dto.GradeActivityQuestionCommand;
import com.uce.brainForge.backEnd.learning.application.command.dto.SubmitActivityAttemptCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.application.command.usecase.GradeActivityQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.SelectActivityAnswerUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.StartActivityAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.SubmitActivityAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import com.uce.brainForge.backEnd.monitoring.application.command.dto.ApplicationRefreshResult;
import com.uce.brainForge.backEnd.monitoring.application.command.dto.RecordSystemLogCommand;
import com.uce.brainForge.backEnd.monitoring.application.command.port.out.ApplicationStateCommandPort;
import com.uce.brainForge.backEnd.monitoring.application.command.usecase.RecordSystemLogUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.command.usecase.RefreshApplicationStateUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.SystemLogReadPort;
import com.uce.brainForge.backEnd.monitoring.application.query.usecase.GetLatestLogsUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.domain.model.LogLevel;
import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;
import com.uce.brainForge.backEnd.monitoring.domain.repository.SystemLogRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonitoringAnalyticsAndInteractiveFlowTest {

    @Test
    void activityInteractiveFlowSavesAnswersWithoutGradingThenAutoGradesOnSubmitAndSupportsPostSubmitOverride() {
        UUID moduleId = UUID.randomUUID();
        UUID activityId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        List<Map<String, Object>> questions = List.of(
                Map.of("questionKey", "q1", "prompt", "2+2?", "correctAnswer", "4", "points", 2),
                Map.of("questionKey", "q2", "prompt", "Capital of Ecuador?", "correctAnswer", "Quito", "points", 2)
        );
        Activity activity = Activity.createNew(moduleId, "Interactive Quiz", "Answer all", questions, 0, 20, null, 2)
                .toBuilder().id(activityId).build();

        List<ActivityAttempt> attempts = new ArrayList<>();
        Map<String, UserProgress> progressStore = new HashMap<>();

        ActivityRepository activityRepo = new ActivityRepository() {
            @Override public Activity save(Activity a) { return a; }
            @Override public Optional<Activity> findById(UUID id) { return id.equals(activityId) ? Optional.of(activity) : Optional.empty(); }
            @Override public Optional<Activity> findByModuleIdAndOrderIndex(UUID mId, int idx) { return Optional.empty(); }
            @Override public boolean existsById(UUID id) { return id.equals(activityId); }
            @Override public void deleteById(UUID id) {}
        };
        ActivityAttemptRepository attemptRepo = new ActivityAttemptRepository() {
            @Override public ActivityAttempt save(ActivityAttempt a) {
                UUID id = a.getId() != null ? a.getId() : UUID.randomUUID();
                ActivityAttempt saved = a.toBuilder().id(id).build();
                attempts.removeIf(item -> item.getId().equals(id));
                attempts.add(saved);
                return saved;
            }
            @Override public Optional<ActivityAttempt> findById(UUID id) { return attempts.stream().filter(a -> a.getId().equals(id)).findFirst(); }
            @Override public Optional<ActivityAttempt> findPendingByActivityIdAndStudentId(UUID aId, UUID sId) {
                return attempts.stream().filter(a -> a.getActivityId().equals(aId) && a.getStudentId().equals(sId) && a.getDeliveryStatus() == DeliveryStatus.PENDING).findFirst();
            }
            @Override public long countByActivityIdAndStudentId(UUID aId, UUID sId) { return attempts.size(); }
            @Override public int findMaxAttemptNumber(UUID aId, UUID sId) { return attempts.stream().mapToInt(ActivityAttempt::getAttemptNumber).max().orElse(0); }
        };
        UserProgressRepository progressRepo = new UserProgressRepository() {
            @Override public UserProgress save(UserProgress p) {
                UserProgress saved = p.toBuilder().id(p.getId() != null ? p.getId() : UUID.randomUUID()).build();
                progressStore.put(p.getStudentId() + ":" + p.getActivityId(), saved);
                return saved;
            }
            @Override public Optional<UserProgress> findByStudentIdAndActivityId(UUID sId, UUID aId) {
                return Optional.ofNullable(progressStore.get(sId + ":" + aId));
            }
            @Override public boolean existsById(UUID id) { return false; }
            @Override public void deleteById(UUID id) {}
        };
        LearningExternalReferencePort extPort = new LearningExternalReferencePort() {
            @Override public boolean moduleExists(UUID mId) { return true; }
            @Override public boolean isModuleEnabledForStudent(UUID mId, UUID sId) { return true; }
            @Override public boolean aiModelExists(UUID aiId) { return true; }
            @Override public boolean userExists(UUID uId) { return true; }
        };

        StartActivityAttemptUseCaseImpl startUseCase = new StartActivityAttemptUseCaseImpl(activityRepo, attemptRepo, progressRepo, extPort);
        SelectActivityAnswerUseCaseImpl selectAnswerUseCase = new SelectActivityAnswerUseCaseImpl(attemptRepo, activityRepo, extPort);
        SubmitActivityAttemptUseCaseImpl submitUseCase = new SubmitActivityAttemptUseCaseImpl(activityRepo, attemptRepo, progressRepo, extPort);
        GradeActivityQuestionUseCaseImpl gradeQuestionUseCase = new GradeActivityQuestionUseCaseImpl(attemptRepo, activityRepo);

        ActivityAttempt started = startUseCase.execute(activityId, studentId);
        assertEquals(DeliveryStatus.PENDING, started.getDeliveryStatus());

        // Select answers incrementally — MUST NOT grade while PENDING
        ActivityAttempt afterQ1 = selectAnswerUseCase.execute(started.getId(), studentId, "q1", "4");
        ActivityAttempt afterQ2 = selectAnswerUseCase.execute(started.getId(), studentId, "q2", "Guayaquil");
        assertEquals(DeliveryStatus.PENDING, afterQ2.getDeliveryStatus());
        assertNull(afterQ1.getScore());
        assertNull(afterQ2.getScore());

        // Post-submission grading MUST be rejected while attempt is PENDING
        BusinessRuleException pendingErr = assertThrows(BusinessRuleException.class, () ->
                gradeQuestionUseCase.execute(new GradeActivityQuestionCommand(started.getId(), "q2", true, BigDecimal.valueOf(2), "Pending")));
        assertEquals("ATTEMPT_NOT_SUBMITTED", pendingErr.getErrorCode());

        // Final submission triggers server-side auto-grading (1/2 correct = 50.00)
        ActivityAttempt submitted = submitUseCase.execute(new SubmitActivityAttemptCommand(
                activityId, studentId, started.getId(), Map.of(), null, null, null));
        assertEquals(DeliveryStatus.COMPLETED, submitted.getDeliveryStatus());
        assertEquals(new BigDecimal("50.00"), submitted.getScore());
        assertEquals(1, submitted.getCorrectCount());
        assertEquals(2, submitted.getTotalCount());

        // Teacher post-submission override grades q2 as correct -> recalculates score to 100.00
        ActivityAttempt regraded = gradeQuestionUseCase.execute(new GradeActivityQuestionCommand(
                submitted.getId(), "q2", true, BigDecimal.valueOf(2), "Accepted answer"));
        assertEquals(DeliveryStatus.GRADED, regraded.getDeliveryStatus());
        assertEquals(new BigDecimal("100.00"), regraded.getScore());
        assertEquals(2, regraded.getCorrectCount());
        assertEquals(2, regraded.getTotalCount());
    }

    @Test
    void evaluationInteractiveFlowSavesAnswersWithoutGradingMergesOnSubmitAndSupportsPostSubmitOverride() {
        UUID moduleId = UUID.randomUUID();
        UUID evalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID q1Id = UUID.randomUUID();
        UUID q2Id = UUID.randomUUID();
        UUID q1OptCorrect = UUID.randomUUID();
        UUID q2OptWrong = UUID.randomUUID();
        UUID q2OptCorrect = UUID.randomUUID();

        Evaluation evaluation = Evaluation.createNew(
                moduleId, "Interactive Exam", "Instructions", List.of(), new BigDecimal("60.00"), false,
                UUID.randomUUID(), 2, 45, "INT-1", null, false, null, null)
                .toBuilder().id(evalId).build();

        EvaluationQuestion q1 = EvaluationQuestion.createNew(evalId, 1, "q1", "Q1?", new BigDecimal("2.00"), 0, Map.of())
                .toBuilder().id(q1Id).build();
        EvaluationQuestion q2 = EvaluationQuestion.createNew(evalId, 1, "q2", "Q2?", new BigDecimal("2.00"), 1, Map.of())
                .toBuilder().id(q2Id).build();

        List<EvaluationQuestionOption> options = List.of(
                EvaluationQuestionOption.createNew(q1Id, "A", "Right", true, 0).toBuilder().id(q1OptCorrect).build(),
                EvaluationQuestionOption.createNew(q2Id, "A", "Right", true, 0).toBuilder().id(q2OptCorrect).build(),
                EvaluationQuestionOption.createNew(q2Id, "B", "Wrong", false, 1).toBuilder().id(q2OptWrong).build()
        );

        List<EvaluationAttempt> attempts = new ArrayList<>();
        Map<UUID, EvaluationAttemptAnswer> savedAnswers = new LinkedHashMap<>();

        EvaluationRepository evalRepo = new EvaluationRepository() {
            @Override public Evaluation save(Evaluation e) { return e; }
            @Override public Optional<Evaluation> findById(UUID id) { return id.equals(evalId) ? Optional.of(evaluation) : Optional.empty(); }
            @Override public Optional<Evaluation> findByCode(String code) { return Optional.empty(); }
            @Override public boolean existsById(UUID id) { return id.equals(evalId); }
            @Override public void deleteById(UUID id) {}
        };
        EvaluationQuestionRepository qRepo = new EvaluationQuestionRepository() {
            @Override public EvaluationQuestion save(EvaluationQuestion q) { return q; }
            @Override public Optional<EvaluationQuestion> findById(UUID id) {
                if (id.equals(q1Id)) return Optional.of(q1);
                if (id.equals(q2Id)) return Optional.of(q2);
                return Optional.empty();
            }
            @Override public List<EvaluationQuestion> findByEvaluationIdAndRevision(UUID eId, int rev) { return List.of(q1, q2); }
            @Override public Optional<EvaluationQuestion> findByEvaluationIdAndRevisionAndOrderIndex(UUID eId, int rev, int idx) { return Optional.empty(); }
            @Override public void deleteById(UUID id) {}
        };
        EvaluationQuestionOptionRepository oRepo = new EvaluationQuestionOptionRepository() {
            @Override public EvaluationQuestionOption save(EvaluationQuestionOption o) { return o; }
            @Override public List<EvaluationQuestionOption> saveAll(List<EvaluationQuestionOption> o) { return o; }
            @Override public Optional<EvaluationQuestionOption> findById(UUID id) { return Optional.empty(); }
            @Override public List<EvaluationQuestionOption> findByQuestionId(UUID qId) { return options.stream().filter(o -> o.getQuestionId().equals(qId)).toList(); }
            @Override public List<EvaluationQuestionOption> findByQuestionIdIn(Collection<UUID> qIds) { return options; }
            @Override public Optional<EvaluationQuestionOption> findByQuestionIdAndOptionKey(UUID qId, String k) { return Optional.empty(); }
            @Override public Optional<EvaluationQuestionOption> findByQuestionIdAndOrderIndex(UUID qId, int i) { return Optional.empty(); }
            @Override public void deleteById(UUID id) {}
        };
        EvaluationAllowedStudentRepository allowedRepo = new EvaluationAllowedStudentRepository() {
            @Override public EvaluationAllowedStudent save(EvaluationAllowedStudent a) { return a; }
            @Override public List<EvaluationAllowedStudent> saveAll(List<EvaluationAllowedStudent> a) { return a; }
            @Override public boolean existsByEvaluationIdAndStudentId(UUID eId, UUID sId) { return true; }
            @Override public long countByEvaluationId(UUID eId) { return 0; }
            @Override public void deleteByEvaluationIdAndStudentId(UUID eId, UUID sId) {}
        };
        EvaluationAttemptRepository attemptRepo = new EvaluationAttemptRepository() {
            @Override public EvaluationAttempt save(EvaluationAttempt attempt) {
                UUID id = attempt.getId() != null ? attempt.getId() : UUID.randomUUID();
                EvaluationAttempt saved = attempt.toBuilder().id(id).build();
                attempts.removeIf(a -> a.getId().equals(id));
                attempts.add(saved);
                return saved;
            }
            @Override public Optional<EvaluationAttempt> findById(UUID id) { return attempts.stream().filter(a -> a.getId().equals(id)).findFirst(); }
            @Override public Optional<EvaluationAttempt> findPendingByEvaluationIdAndStudentId(UUID eId, UUID sId) {
                return attempts.stream().filter(a -> a.getDeliveryStatus() == DeliveryStatus.PENDING).findFirst();
            }
            @Override public long countByEvaluationIdAndStudentId(UUID eId, UUID sId) { return attempts.size(); }
            @Override public int findMaxAttemptNumber(UUID eId, UUID sId) { return attempts.stream().mapToInt(EvaluationAttempt::getAttemptNumber).max().orElse(0); }
            @Override public void deleteById(UUID id) { attempts.removeIf(a -> a.getId().equals(id)); }
        };
        EvaluationAttemptAnswerRepository answerRepo = new EvaluationAttemptAnswerRepository() {
            @Override public List<EvaluationAttemptAnswer> saveAll(List<EvaluationAttemptAnswer> ans) {
                for (EvaluationAttemptAnswer item : ans) {
                    savedAnswers.put(item.getQuestionId(), item);
                }
                return ans;
            }
            @Override public List<EvaluationAttemptAnswer> findByAttemptId(UUID aId) { return new ArrayList<>(savedAnswers.values()); }
        };
        EvaluationExternalReferencePort extPort = new EvaluationExternalReferencePort() {
            @Override public boolean moduleExists(UUID mId) { return true; }
            @Override public boolean isModuleEnabledForStudent(UUID mId, UUID sId) { return true; }
            @Override public boolean userExists(UUID uId) { return true; }
        };

        StartEvaluationAttemptUseCaseImpl startUseCase = new StartEvaluationAttemptUseCaseImpl(evalRepo, qRepo, oRepo, allowedRepo, attemptRepo, extPort);
        SelectEvaluationAnswerUseCaseImpl selectUseCase = new SelectEvaluationAnswerUseCaseImpl(attemptRepo, evalRepo, allowedRepo, extPort);
        SubmitEvaluationAttemptUseCaseImpl submitUseCase = new SubmitEvaluationAttemptUseCaseImpl(evalRepo, qRepo, oRepo, allowedRepo, attemptRepo, answerRepo, extPort);
        GradeEvaluationQuestionUseCaseImpl gradeQuestionUseCase = new GradeEvaluationQuestionUseCaseImpl(attemptRepo, answerRepo, evalRepo, qRepo);

        EvaluationAttempt started = startUseCase.execute(evalId, studentId, null, null);
        // Save answers incrementally via select-answer (by questionKey and optionId/key)
        EvaluationAttempt afterSelect1 = selectUseCase.execute(started.getId(), studentId, "q1", q1OptCorrect.toString());
        EvaluationAttempt afterSelect2 = selectUseCase.execute(started.getId(), studentId, "q2", "B");
        assertEquals(DeliveryStatus.PENDING, afterSelect2.getDeliveryStatus());
        assertNull(afterSelect1.getScore());
        assertNull(afterSelect2.getScore());

        // Reject grading while PENDING
        BusinessRuleException pendingErr = assertThrows(BusinessRuleException.class, () ->
                gradeQuestionUseCase.execute(new GradeEvaluationQuestionCommand(started.getId(), q2Id, true, new BigDecimal("2.00"))));
        assertEquals("ATTEMPT_NOT_SUBMITTED", pendingErr.getErrorCode());

        // Submit without re-sending answers -> merges saved answers and auto-grades (1/2 = 50.00)
        EvaluationAttempt submitted = submitUseCase.execute(new SubmitEvaluationAttemptCommand(
                evalId, studentId, started.getId(), Map.of(), Map.of()));
        assertEquals(DeliveryStatus.SUBMITTED, submitted.getDeliveryStatus());
        assertEquals(new BigDecimal("50.00"), submitted.getScore());
        assertEquals(1, submitted.getCorrectCount());
        assertEquals(2, submitted.getTotalCount());

        // Post-submission override awards 1.00 partial credit on q2 -> total 3.00/4.00 = 75.00
        EvaluationAttempt regraded = gradeQuestionUseCase.execute(new GradeEvaluationQuestionCommand(
                submitted.getId(), q2Id, true, new BigDecimal("1.00")));
        assertEquals(new BigDecimal("75.00"), regraded.getScore());
        assertEquals(2, regraded.getCorrectCount());
    }

    @Test
    void monitoringRecordsLogsClampsLatestLimitAndRefreshesCaches() {
        List<SystemLog> savedLogs = new ArrayList<>();
        SystemLogRepository repo = log -> {
            SystemLog persisted = log.toBuilder().id(UUID.randomUUID()).build();
            savedLogs.add(persisted);
            return persisted;
        };

        UUID actorId = UUID.randomUUID();
        RecordSystemLogUseCaseImpl recordUseCase = new RecordSystemLogUseCaseImpl(repo);
        SystemLog recorded = recordUseCase.execute(new RecordSystemLogCommand(
                "warn", "security", "LOGIN_RETRY", actorId, "user", actorId.toString(),
                "Repeated login failure", Map.of("attempts", 3), "127.0.0.1"));
        assertEquals(LogLevel.WARN, recorded.getLevel());
        assertEquals(1, savedLogs.size());

        ApplicationStateCommandPort statePort = new ApplicationStateCommandPort() {
            @Override public List<String> clearAllCaches() { return List.of("users", "settings"); }
            @Override public boolean isDatabaseHealthy() { return true; }
        };
        RefreshApplicationStateUseCaseImpl refreshUseCase = new RefreshApplicationStateUseCaseImpl(statePort, repo);
        ApplicationRefreshResult refreshResult = refreshUseCase.execute(actorId);
        assertEquals("UP", refreshResult.status());
        assertEquals(List.of("users", "settings"), refreshResult.clearedCaches());
        assertTrue(refreshResult.databaseHealthy());
        assertEquals(2, savedLogs.size());
        assertEquals("REFRESH_APPLICATION_STATE", savedLogs.get(1).getAction());

        final int[] requestedLimit = new int[1];
        SystemLogReadPort readPort = new SystemLogReadPort() {
            @Override public PageResult<SystemLogView> findFiltered(String l, String c, UUID a, String q, OffsetDateTime f, OffsetDateTime t, PageQuery pq) {
                return PageResult.of(List.of(), 0, 20, 0);
            }
            @Override public List<SystemLogView> findLatest(int limit) {
                requestedLimit[0] = limit;
                return List.of(new SystemLogView(
                        UUID.randomUUID(), "INFO", "monitoring", "REFRESH_APPLICATION_STATE",
                        actorId, "application", "brainforge-backend", "Refreshed",
                        Map.of(), null, OffsetDateTime.now(ZoneOffset.UTC)));
            }
            @Override public Optional<SystemLogView> findById(UUID id) { return Optional.empty(); }
        };
        GetLatestLogsUseCaseImpl latestUseCase = new GetLatestLogsUseCaseImpl(readPort);
        assertEquals(1, latestUseCase.execute(500).size());
        assertEquals(100, requestedLimit[0], "Limit must be clamped to max 100");
        latestUseCase.execute(0);
        assertEquals(1, requestedLimit[0], "Limit must be clamped to min 1");
    }

    @Test
    void excelAndPdfReportGeneratorsProduceValidReadableFiles() throws IOException {
        PoiExcelReportGeneratorAdapter excelAdapter = new PoiExcelReportGeneratorAdapter();
        byte[] xlsxBytes = excelAdapter.generateWorkbook(
                "Resultados/UCE:2026",
                List.of("Estudiante", "Promedio", "Aprobado"),
                List.of(
                        List.of("Ana Pérez", new BigDecimal("92.50"), true),
                        List.of("Carlos Ruiz", new BigDecimal("54.00"), false)
                )
        );
        assertTrue(xlsxBytes.length > 0);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsxBytes))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Resultados_UCE_2026", wb.getSheetName(0));
            assertEquals("Estudiante", wb.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
            assertEquals("Ana Pérez", wb.getSheetAt(0).getRow(1).getCell(0).getStringCellValue());
            assertEquals(92.50, wb.getSheetAt(0).getRow(1).getCell(1).getNumericCellValue(), 0.001);
        }

        PdfBoxReportGeneratorAdapter pdfAdapter = new PdfBoxReportGeneratorAdapter();
        byte[] pdfBytes = pdfAdapter.generateTableReport(
                "Reporte Académico — BrainForge",
                "Curso: Inteligencia Artificial",
                Map.of("Estudiante", "Ana Pérez", "Promedio General", "92.50"),
                List.of("Módulo", "Tipo", "Nota"),
                List.of(List.of("Unidad 1", "Evaluación", "92.50"))
        );
        assertTrue(pdfBytes.length > 100);
        try (PDDocument doc = Loader.loadPDF(pdfBytes)) {
            assertEquals(1, doc.getNumberOfPages());
            String text = new PDFTextStripper().getText(doc);
            assertTrue(text.contains("Reporte Academico"));
            assertTrue(text.contains("Ana Perez"));
            assertTrue(text.contains("92.50"));
        }
    }

    @Test
    void initialAdminSeederIsIdempotentAndCreatesVerifiedAdminOnlyWhenMissing() {
        List<User> users = new ArrayList<>();
        UserRepository userRepo = new UserRepository() {
            @Override public User save(User user) {
                User saved = user.toBuilder().id(user.getId() != null ? user.getId() : UUID.randomUUID()).build();
                users.add(saved);
                return saved;
            }
            @Override public Optional<User> findById(UUID id) { return Optional.empty(); }
            @Override public Optional<User> findByEmail(Email email) { return Optional.empty(); }
            @Override public boolean existsByEmail(Email email) { return users.stream().anyMatch(u -> u.getEmail().equals(email)); }
            @Override public boolean existsById(UUID id) { return false; }
            @Override public long countActiveByRole(UserRole role) { return users.stream().filter(u -> u.getRole() == role && u.isActive()).count(); }
            @Override public void deleteById(UUID id) {}
        };
        PasswordHasher hasher = new PasswordHasher() {
            @Override public String encode(String rawPassword) { return "HASHED:" + rawPassword; }
            @Override public boolean matches(String rawPassword, String encodedPassword) { return ("HASHED:" + rawPassword).equals(encodedPassword); }
        };

        InitialAdminSeeder seeder = new InitialAdminSeeder(
                userRepo, hasher, "admin@brainforge.local", "Admin123*Secret", "BrainForge Administrator");

        seeder.run(new DefaultApplicationArguments());
        assertEquals(1, users.size());
        assertEquals(UserRole.ADMIN, users.get(0).getRole());
        assertTrue(users.get(0).isActive());
        assertTrue(users.get(0).isEmailVerified());

        // Second execution must be a no-op
        seeder.run(new DefaultApplicationArguments());
        assertEquals(1, users.size());
    }
}
