package com.uce.brainForge.backEnd.learning.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.command.dto.GradeActivityQuestionCommand;
import com.uce.brainForge.backEnd.learning.application.command.dto.SubmitActivityAttemptCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.GradeActivityQuestionUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SelectActivityAnswerUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.StartActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SubmitActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptQuestionsView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptReviewView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetActivityAttemptByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListFilteredActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.LoadActivityAttemptQuestionsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ReviewActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.GradeActivityQuestionRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.SelectActivityAnswerRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.SubmitActivityAttemptRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response.ActivityAttemptResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/activity-attempts")
@Tag(name = "Activity Attempts", description = "Student activity attempt lifecycle, answer selection, post-submission grading, and review")
public class ActivityAttemptController {

    private final StartActivityAttemptUseCase startActivityAttemptUseCase;
    private final SelectActivityAnswerUseCase selectActivityAnswerUseCase;
    private final SubmitActivityAttemptUseCase submitActivityAttemptUseCase;
    private final GradeActivityQuestionUseCase gradeActivityQuestionUseCase;
    private final GetActivityAttemptByIdUseCase getActivityAttemptByIdUseCase;
    private final ListActivityAttemptsUseCase listActivityAttemptsUseCase;
    private final ListFilteredActivityAttemptsUseCase listFilteredActivityAttemptsUseCase;
    private final ListStudentActivityAttemptsUseCase listStudentActivityAttemptsUseCase;
    private final LoadActivityAttemptQuestionsUseCase loadActivityAttemptQuestionsUseCase;
    private final ReviewActivityAttemptUseCase reviewActivityAttemptUseCase;
    private final SecurityUtils securityUtils;

    public ActivityAttemptController(StartActivityAttemptUseCase startActivityAttemptUseCase,
                                     SelectActivityAnswerUseCase selectActivityAnswerUseCase,
                                     SubmitActivityAttemptUseCase submitActivityAttemptUseCase,
                                     GradeActivityQuestionUseCase gradeActivityQuestionUseCase,
                                     GetActivityAttemptByIdUseCase getActivityAttemptByIdUseCase,
                                     ListActivityAttemptsUseCase listActivityAttemptsUseCase,
                                     ListFilteredActivityAttemptsUseCase listFilteredActivityAttemptsUseCase,
                                     ListStudentActivityAttemptsUseCase listStudentActivityAttemptsUseCase,
                                     LoadActivityAttemptQuestionsUseCase loadActivityAttemptQuestionsUseCase,
                                     ReviewActivityAttemptUseCase reviewActivityAttemptUseCase,
                                     SecurityUtils securityUtils) {
        this.startActivityAttemptUseCase = startActivityAttemptUseCase;
        this.selectActivityAnswerUseCase = selectActivityAnswerUseCase;
        this.submitActivityAttemptUseCase = submitActivityAttemptUseCase;
        this.gradeActivityQuestionUseCase = gradeActivityQuestionUseCase;
        this.getActivityAttemptByIdUseCase = getActivityAttemptByIdUseCase;
        this.listActivityAttemptsUseCase = listActivityAttemptsUseCase;
        this.listFilteredActivityAttemptsUseCase = listFilteredActivityAttemptsUseCase;
        this.listStudentActivityAttemptsUseCase = listStudentActivityAttemptsUseCase;
        this.loadActivityAttemptQuestionsUseCase = loadActivityAttemptQuestionsUseCase;
        this.reviewActivityAttemptUseCase = reviewActivityAttemptUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List and filter activity deliveries/notes across courses and students (paginated)")
    public ResponseEntity<PageResult<ActivityAttemptResponse>> listFiltered(
            @RequestParam(required = false) UUID activityId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listFilteredActivityAttemptsUseCase
                .execute(activityId, courseId, studentId, status, PageQuery.of(page, size))
                .map(ActivityAttemptResponse::fromView));
    }

    @PostMapping("/activity/{activityId}/start")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Start (or resume pending) attempt for an activity")
    public ResponseEntity<ActivityAttemptResponse> start(@PathVariable UUID activityId, Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var started = startActivityAttemptUseCase.execute(activityId, studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ActivityAttemptResponse.fromDomain(started));
    }

    @GetMapping("/{attemptId}/questions")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Load sanitized questions and currently saved answers for an active attempt")
    public ResponseEntity<ActivityAttemptQuestionsView> loadQuestions(@PathVariable UUID attemptId,
                                                                      Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(loadActivityAttemptQuestionsUseCase.execute(attemptId, studentId));
    }

    @PutMapping("/{attemptId}/answers")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Save a selected answer on an in-progress attempt (graded only upon final submission)")
    public ResponseEntity<ActivityAttemptResponse> selectAnswer(@PathVariable UUID attemptId,
                                                                @Valid @RequestBody SelectActivityAnswerRequest request,
                                                                Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var updated = selectActivityAnswerUseCase.execute(attemptId, studentId, request.questionKey(), request.answer());
        return ResponseEntity.ok(ActivityAttemptResponse.fromDomain(updated));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit and finalize an activity attempt (auto-grades questions upon delivery)")
    public ResponseEntity<ActivityAttemptResponse> submit(@Valid @RequestBody SubmitActivityAttemptRequest request,
                                                          Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var submitted = submitActivityAttemptUseCase.execute(new SubmitActivityAttemptCommand(
                request.activityId(), studentId, request.attemptId(), request.progressData(),
                request.score(), request.correctCount(), request.totalCount()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(ActivityAttemptResponse.fromDomain(submitted));
    }

    @PatchMapping("/{attemptId}/grade-question")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Grade an individual question of a submitted activity attempt and recalculate total score")
    public ResponseEntity<ActivityAttemptResponse> gradeQuestion(@PathVariable UUID attemptId,
                                                                 @Valid @RequestBody GradeActivityQuestionRequest request) {
        var graded = gradeActivityQuestionUseCase.execute(new GradeActivityQuestionCommand(
                attemptId, request.questionKey(), request.correct(), request.earnedPoints(), request.feedback()
        ));
        return ResponseEntity.ok(ActivityAttemptResponse.fromDomain(graded));
    }

    @GetMapping("/{attemptId}/review")
    @Operation(summary = "Review a completed activity attempt (students restricted to own completed attempts)")
    public ResponseEntity<ActivityAttemptReviewView> review(@PathVariable UUID attemptId,
                                                            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(reviewActivityAttemptUseCase.execute(attemptId, requester));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an activity attempt by ID (owner student, professor, or admin)")
    public ResponseEntity<ActivityAttemptResponse> getById(@PathVariable UUID id, Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(ActivityAttemptResponse.fromView(
                getActivityAttemptByIdUseCase.execute(id, requester)));
    }

    @GetMapping("/activity/{activityId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List all student attempts for an activity")
    public ResponseEntity<List<ActivityAttemptResponse>> listByActivity(@PathVariable UUID activityId) {
        return ResponseEntity.ok(listActivityAttemptsUseCase.execute(activityId)
                .stream().map(ActivityAttemptResponse::fromView).toList());
    }

    @GetMapping("/activity/{activityId}/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List authenticated student's attempts for an activity")
    public ResponseEntity<List<ActivityAttemptResponse>> listMine(@PathVariable UUID activityId,
                                                                  Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listStudentActivityAttemptsUseCase
                .execute(activityId, requester.userId(), requester)
                .stream().map(ActivityAttemptResponse::fromView).toList());
    }

    @GetMapping("/activity/{activityId}/student/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN', 'STUDENT')")
    @Operation(summary = "List a student's attempts for an activity (students restricted to their own ID)")
    public ResponseEntity<List<ActivityAttemptResponse>> listByStudent(@PathVariable UUID activityId,
                                                                       @PathVariable UUID studentId,
                                                                       Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listStudentActivityAttemptsUseCase
                .execute(activityId, studentId, requester)
                .stream().map(ActivityAttemptResponse::fromView).toList());
    }
}
