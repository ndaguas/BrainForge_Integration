package com.uce.brainForge.backEnd.usecases;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.application.command.usecase.GrantModuleAccessToCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.RevokeModuleAccessFromCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.ModuleAccessRepository;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.ParsedEvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.SubmitEvaluationAttemptCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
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
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.parser.EvaluationFileParserAdapter;
import com.uce.brainForge.backEnd.learning.application.command.dto.SubmitActivityAttemptCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.application.command.usecase.SubmitActivityAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.model.ProgressStatus;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoursesLearningEvaluationsUseCaseTest {

    @Test
    void bulkGrantRevokeAndRegrantModuleAccessAcrossCourseStudents() {
        UUID professorId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID moduleId = UUID.randomUUID();
        UUID s1 = UUID.randomUUID();
        UUID s2 = UUID.randomUUID();
        AuthenticatedUser professor = new AuthenticatedUser(professorId, "prof@uce.edu.ec", UserRole.PROFESSOR);

        Course course = Course.createNew(
                "AI 101", "Desc", UUID.randomUUID(), null, null, professorId, professorId, "A", "AI101")
                .toBuilder().id(courseId).build();
        CourseModule module = CourseModule.createNew(courseId, "m1", "Intro", null, 0, "online")
                .toBuilder().id(moduleId).build();

        Map<UUID, ModuleAccess> accessByStudent = new HashMap<>();
        ModuleAccessRepository accessRepo = new ModuleAccessRepository() {
            @Override
            public ModuleAccess save(ModuleAccess access) {
                ModuleAccess persisted = access.toBuilder().id(access.getId() != null ? access.getId() : UUID.randomUUID()).build();
                accessByStudent.put(persisted.getStudentId(), persisted);
                return persisted;
            }

            @Override
            public List<ModuleAccess> saveAll(List<ModuleAccess> accesses) {
                return accesses.stream().map(this::save).toList();
            }

            @Override
            public Optional<ModuleAccess> findByModuleIdAndStudentId(UUID mId, UUID sId) {
                return Optional.ofNullable(accessByStudent.get(sId));
            }

            @Override
            public List<ModuleAccess> findByModuleIdAndStudentIdIn(UUID mId, List<UUID> studentIds) {
                return studentIds.stream().map(accessByStudent::get).filter(a -> a != null).toList();
            }
        };

        CourseModuleRepository moduleRepo = new CourseModuleRepository() {
            @Override public CourseModule save(CourseModule m) { return m; }
            @Override public Optional<CourseModule> findById(UUID id) { return id.equals(moduleId) ? Optional.of(module) : Optional.empty(); }
            @Override public Optional<CourseModule> findByCourseIdAndOrderIndex(UUID cId, int idx) { return Optional.empty(); }
            @Override public Optional<CourseModule> findByCourseIdAndModuleKey(UUID cId, String key) { return Optional.empty(); }
            @Override public boolean existsById(UUID id) { return id.equals(moduleId); }
            @Override public void deleteById(UUID id) {}
        };

        CourseRepository courseRepo = new CourseRepository() {
            @Override public Course save(Course c) { return c; }
            @Override public Optional<Course> findById(UUID id) { return id.equals(courseId) ? Optional.of(course) : Optional.empty(); }
            @Override public Optional<Course> findByCode(String code) { return Optional.empty(); }
            @Override public boolean existsById(UUID id) { return id.equals(courseId); }
            @Override public void deleteById(UUID id) {}
        };

        CourseStudentRepository studentRepo = new CourseStudentRepository() {
            @Override public CourseStudent save(CourseStudent e) { return e; }
            @Override public Optional<CourseStudent> findByCourseIdAndStudentId(UUID cId, UUID sId) { return Optional.empty(); }
            @Override public List<UUID> findStudentIdsByCourseId(UUID cId) { return cId.equals(courseId) ? List.of(s1, s2) : List.of(); }
            @Override public boolean existsByCourseIdAndStudentId(UUID cId, UUID sId) { return cId.equals(courseId) && (sId.equals(s1) || sId.equals(s2)); }
            @Override public void deleteByCourseIdAndStudentId(UUID cId, UUID sId) {}
        };

        GrantModuleAccessToCourseUseCaseImpl grantUseCase =
                new GrantModuleAccessToCourseUseCaseImpl(accessRepo, moduleRepo, courseRepo, studentRepo);
        RevokeModuleAccessFromCourseUseCaseImpl revokeUseCase =
                new RevokeModuleAccessFromCourseUseCaseImpl(accessRepo, moduleRepo, courseRepo, studentRepo);
        OffsetDateTime expires = OffsetDateTime.now(ZoneOffset.UTC).plusDays(5);

        List<ModuleAccess> granted = grantUseCase.execute(
                new SetModuleAccessCommand(courseId, moduleId, null, true, expires, "Week 1", professor));
        assertEquals(2, granted.size());
        assertTrue(granted.stream().allMatch(a -> a.isEnabled() && a.getDisabledAt() == null));

        List<ModuleAccess> revoked = revokeUseCase.execute(
                new SetModuleAccessCommand(courseId, moduleId, null, false, null, "Closed", professor));
        assertEquals(2, revoked.size());
        assertTrue(revoked.stream().allMatch(a -> !a.isEnabled() && a.getDisabledAt() != null));

        List<ModuleAccess> regranted = grantUseCase.execute(
                new SetModuleAccessCommand(courseId, moduleId, null, true, expires, "Reopened", professor));
        assertEquals(2, regranted.size());
        assertTrue(regranted.stream().allMatch(a -> a.isEnabled() && a.getDisabledAt() == null));
    }

    @Test
    void activityAttemptsIncrementSequentiallyAndSyncUserProgress() {
        UUID moduleId = UUID.randomUUID();
        UUID activityId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        Activity activity = Activity.createNew(moduleId, "Lab 1", "Do work", List.of(), 0, 30, null, 2)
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
            @Override
            public ActivityAttempt save(ActivityAttempt attempt) {
                UUID id = attempt.getId() != null ? attempt.getId() : UUID.randomUUID();
                ActivityAttempt persisted = attempt.toBuilder().id(id).build();
                attempts.removeIf(a -> a.getId().equals(id));
                attempts.add(persisted);
                return persisted;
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
                UserProgress persisted = p.toBuilder().id(p.getId() != null ? p.getId() : UUID.randomUUID()).build();
                progressStore.put(p.getStudentId() + ":" + p.getActivityId(), persisted);
                return persisted;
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

        SubmitActivityAttemptUseCaseImpl submitUseCase =
                new SubmitActivityAttemptUseCaseImpl(activityRepo, attemptRepo, progressRepo, extPort);

        ActivityAttempt a1 = submitUseCase.execute(new SubmitActivityAttemptCommand(
                activityId, studentId, null, Map.of("step", 1), new BigDecimal("70.00"), 7, 10));
        ActivityAttempt a2 = submitUseCase.execute(new SubmitActivityAttemptCommand(
                activityId, studentId, null, Map.of("step", 2), new BigDecimal("95.00"), 10, 10));

        assertEquals(1, a1.getAttemptNumber());
        assertEquals(2, a2.getAttemptNumber());
        assertThrows(BusinessRuleException.class, () -> submitUseCase.execute(new SubmitActivityAttemptCommand(
                activityId, studentId, null, Map.of("step", 3), new BigDecimal("100.00"), 10, 10)));

        UserProgress progress = progressStore.get(studentId + ":" + activityId);
        assertNotNull(progress);
        assertEquals(ProgressStatus.COMPLETED, progress.getStatus());
        assertEquals(new BigDecimal("100.00"), progress.getProgressPct());
    }

    @Test
    void evaluationAttemptGradesNormalizedQuestionsTo0To100ScaleAndStoresAnswers() {
        UUID moduleId = UUID.randomUUID();
        UUID evalId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID q1Id = UUID.randomUUID();
        UUID q2Id = UUID.randomUUID();
        UUID q1OptCorrect = UUID.randomUUID();
        UUID q1OptWrong = UUID.randomUUID();
        UUID q2OptCorrect = UUID.randomUUID();
        UUID q2OptWrong = UUID.randomUUID();

        Evaluation evaluation = Evaluation.createNew(
                moduleId, "Final", "Exam", List.of(), new BigDecimal("60.00"), false,
                UUID.randomUUID(), 2, 45, "FIN-1", null, false, null, null)
                .toBuilder().id(evalId).build();

        EvaluationQuestion q1 = EvaluationQuestion.createNew(evalId, 1, "q1", "Q1?", new BigDecimal("60.00"), 0, Map.of())
                .toBuilder().id(q1Id).build();
        EvaluationQuestion q2 = EvaluationQuestion.createNew(evalId, 1, "q2", "Q2?", new BigDecimal("90.00"), 1, Map.of())
                .toBuilder().id(q2Id).build();

        List<EvaluationQuestionOption> options = List.of(
                EvaluationQuestionOption.createNew(q1Id, "A", "Right", true, 0).toBuilder().id(q1OptCorrect).build(),
                EvaluationQuestionOption.createNew(q1Id, "B", "Wrong", false, 1).toBuilder().id(q1OptWrong).build(),
                EvaluationQuestionOption.createNew(q2Id, "A", "Right", true, 0).toBuilder().id(q2OptCorrect).build(),
                EvaluationQuestionOption.createNew(q2Id, "B", "Wrong", false, 1).toBuilder().id(q2OptWrong).build()
        );

        List<EvaluationAttempt> attempts = new ArrayList<>();
        List<EvaluationAttemptAnswer> savedAnswers = new ArrayList<>();

        EvaluationRepository evalRepo = new EvaluationRepository() {
            @Override public Evaluation save(Evaluation e) { return e; }
            @Override public Optional<Evaluation> findById(UUID id) { return id.equals(evalId) ? Optional.of(evaluation) : Optional.empty(); }
            @Override public Optional<Evaluation> findByCode(String code) { return Optional.empty(); }
            @Override public boolean existsById(UUID id) { return id.equals(evalId); }
            @Override public void deleteById(UUID id) {}
        };
        EvaluationQuestionRepository qRepo = new EvaluationQuestionRepository() {
            @Override public EvaluationQuestion save(EvaluationQuestion q) { return q; }
            @Override public Optional<EvaluationQuestion> findById(UUID id) { return Optional.empty(); }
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
                EvaluationAttempt persisted = attempt.toBuilder().id(id).build();
                attempts.removeIf(a -> a.getId().equals(id));
                attempts.add(persisted);
                return persisted;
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
                savedAnswers.addAll(ans);
                return ans;
            }
            @Override public List<EvaluationAttemptAnswer> findByAttemptId(UUID aId) { return savedAnswers; }
        };
        EvaluationExternalReferencePort extPort = new EvaluationExternalReferencePort() {
            @Override public boolean moduleExists(UUID mId) { return true; }
            @Override public boolean isModuleEnabledForStudent(UUID mId, UUID sId) { return true; }
            @Override public boolean userExists(UUID uId) { return true; }
        };

        StartEvaluationAttemptUseCaseImpl startUseCase = new StartEvaluationAttemptUseCaseImpl(
                evalRepo, qRepo, oRepo, allowedRepo, attemptRepo, extPort);
        SubmitEvaluationAttemptUseCaseImpl submitUseCase = new SubmitEvaluationAttemptUseCaseImpl(
                evalRepo, qRepo, oRepo, allowedRepo, attemptRepo, answerRepo, extPort);

        EvaluationAttempt started = startUseCase.execute(evalId, studentId, null, null);
        assertEquals(DeliveryStatus.PENDING, started.getDeliveryStatus());
        assertEquals(1, started.getAttemptNumber());
        assertNotNull(started.getDeadlineAt());

        // Total possible points = 60 + 90 = 150 (> 100!); student earns 90 -> normalized score = 60.00!
        EvaluationAttempt submitted = submitUseCase.execute(new SubmitEvaluationAttemptCommand(
                evalId, studentId, started.getId(), Map.of(),
                Map.of(q1Id, q1OptWrong, q2Id, q2OptCorrect)));

        assertEquals(DeliveryStatus.SUBMITTED, submitted.getDeliveryStatus());
        assertEquals(new BigDecimal("60.00"), submitted.getScore());
        assertEquals(1, submitted.getCorrectCount());
        assertEquals(2, submitted.getTotalCount());
        assertEquals(2, savedAnswers.size());
    }

    @Test
    void evaluationFileParserHandlesCsvAndJsonCleanlyWithJackson3() {
        EvaluationFileParserAdapter parser = new EvaluationFileParserAdapter(new ObjectMapper());

        String csv = "prompt,options,correctAnswer,points,justification\n"
                + "\"Capital of Ecuador, South America?\",\"Quito;Guayaquil;Cuenca\",\"Quito\",2.50,\"Quito is the capital\"\n";
        List<ParsedEvaluationQuestion> fromCsv = parser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)), "exam.csv");
        assertEquals(1, fromCsv.size());
        assertEquals("Capital of Ecuador, South America?", fromCsv.get(0).prompt());
        assertEquals(new BigDecimal("2.50"), fromCsv.get(0).points());
        assertEquals(3, fromCsv.get(0).options().size());
        assertTrue(fromCsv.get(0).options().get(0).correct());
        assertFalse(fromCsv.get(0).options().get(1).correct());

        String json = """
                [
                  {
                    "questionKey": "q_1",
                    "prompt": "2 + 2?",
                    "points": 1.00,
                    "options": [
                      {"optionKey": "A", "optionText": "3", "isCorrect": false},
                      {"optionKey": "B", "optionText": "4", "isCorrect": true}
                    ]
                  }
                ]
                """;
        List<ParsedEvaluationQuestion> fromJson = parser.parse(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "exam.json");
        assertEquals(1, fromJson.size());
        assertEquals("q_1", fromJson.get(0).questionKey());
        assertTrue(fromJson.get(0).options().get(1).correct());
    }
}
