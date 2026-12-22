package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.GradeEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.SubmitEvaluationAttemptCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.GradeEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.GradeEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.SelectEvaluationAnswerUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.StartEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.SubmitEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptQuestionsView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptReviewView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationSummaryView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetStudentEvaluationSummaryUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListFilteredEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListStudentEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.LoadEvaluationAttemptQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ReviewEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.GradeEvaluationAttemptRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.GradeEvaluationQuestionRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.SelectEvaluationAnswerRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.StartEvaluationAttemptRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.SubmitEvaluationAttemptRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.response.EvaluationAttemptResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/evaluation-attempts")
@Tag(name = "Evaluation Attempts", description = "Evaluation attempt start, answer selection, submission, post-submission grading, summary, and review")
public class EvaluationAttemptController {

    private final StartEvaluationAttemptUseCase startAttemptUseCase;
    private final SelectEvaluationAnswerUseCase selectAnswerUseCase;
    private final SubmitEvaluationAttemptUseCase submitAttemptUseCase;
    private final GradeEvaluationAttemptUseCase gradeAttemptUseCase;
    private final GradeEvaluationQuestionUseCase gradeQuestionUseCase;
    private final DeleteEvaluationAttemptUseCase deleteAttemptUseCase;
    private final ListEvaluationAttemptsUseCase listEvaluationAttemptsUseCase;
    private final ListFilteredEvaluationAttemptsUseCase listFilteredEvaluationAttemptsUseCase;
    private final ListStudentEvaluationAttemptsUseCase listStudentEvaluationAttemptsUseCase;
    private final LoadEvaluationAttemptQuestionsUseCase loadAttemptQuestionsUseCase;
    private final GetStudentEvaluationSummaryUseCase getStudentEvaluationSummaryUseCase;
    private final ReviewEvaluationAttemptUseCase reviewEvaluationAttemptUseCase;
    private final SecurityUtils securityUtils;

    public EvaluationAttemptController(StartEvaluationAttemptUseCase startAttemptUseCase,
                                       SelectEvaluationAnswerUseCase selectAnswerUseCase,
                                       SubmitEvaluationAttemptUseCase submitAttemptUseCase,
                                       GradeEvaluationAttemptUseCase gradeAttemptUseCase,
                                       GradeEvaluationQuestionUseCase gradeQuestionUseCase,
                                       DeleteEvaluationAttemptUseCase deleteAttemptUseCase,
                                       ListEvaluationAttemptsUseCase listEvaluationAttemptsUseCase,
                                       ListFilteredEvaluationAttemptsUseCase listFilteredEvaluationAttemptsUseCase,
                                       ListStudentEvaluationAttemptsUseCase listStudentEvaluationAttemptsUseCase,
                                       LoadEvaluationAttemptQuestionsUseCase loadAttemptQuestionsUseCase,
                                       GetStudentEvaluationSummaryUseCase getStudentEvaluationSummaryUseCase,
                                       ReviewEvaluationAttemptUseCase reviewEvaluationAttemptUseCase,
                                       SecurityUtils securityUtils) {
        this.startAttemptUseCase = startAttemptUseCase;
        this.selectAnswerUseCase = selectAnswerUseCase;
        this.submitAttemptUseCase = submitAttemptUseCase;
        this.gradeAttemptUseCase = gradeAttemptUseCase;
        this.gradeQuestionUseCase = gradeQuestionUseCase;
        this.deleteAttemptUseCase = deleteAttemptUseCase;
        this.listEvaluationAttemptsUseCase = listEvaluationAttemptsUseCase;
        this.listFilteredEvaluationAttemptsUseCase = listFilteredEvaluationAttemptsUseCase;
        this.listStudentEvaluationAttemptsUseCase = listStudentEvaluationAttemptsUseCase;
        this.loadAttemptQuestionsUseCase = loadAttemptQuestionsUseCase;
        this.getStudentEvaluationSummaryUseCase = getStudentEvaluationSummaryUseCase;
        this.reviewEvaluationAttemptUseCase = reviewEvaluationAttemptUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List and filter evaluation deliveries/notes across courses and students (paginated)")
    public ResponseEntity<PageResult<EvaluationAttemptResponse>> listFiltered(
            @RequestParam(required = false) UUID evaluationId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listFilteredEvaluationAttemptsUseCase
                .execute(evaluationId, courseId, studentId, status, PageQuery.of(page, size))
                .map(v -> EvaluationAttemptResponse.fromView(v, false)));
    }

    @PostMapping("/start")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Start (or resume pending) evaluation attempt with server-side deadline & question snapshot")
    public ResponseEntity<EvaluationAttemptResponse> start(@Valid @RequestBody StartEvaluationAttemptRequest request,
                                                           Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var started = startAttemptUseCase.execute(
                request.evaluationId(), studentId, request.accessCode(), request.pinCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EvaluationAttemptResponse.sanitizedFromDomain(started));
    }

    @GetMapping("/{attemptId}/questions")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Load sanitized questions and currently saved answers for an active evaluation attempt")
    public ResponseEntity<EvaluationAttemptQuestionsView> loadQuestions(@PathVariable UUID attemptId,
                                                                        Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(loadAttemptQuestionsUseCase.execute(attemptId, studentId));
    }

    @PutMapping("/{attemptId}/answers")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Save a selected answer on an in-progress evaluation attempt (graded only upon final submission)")
    public ResponseEntity<EvaluationAttemptResponse> selectAnswer(@PathVariable UUID attemptId,
                                                                  @Valid @RequestBody SelectEvaluationAnswerRequest request,
                                                                  Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var updated = selectAnswerUseCase.execute(attemptId, studentId, request.questionKey(), request.answer());
        return ResponseEntity.ok(EvaluationAttemptResponse.sanitizedFromDomain(updated));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit and finalize an evaluation attempt and compute normalized 0-100 score")
    public ResponseEntity<EvaluationAttemptResponse> submit(@Valid @RequestBody SubmitEvaluationAttemptRequest request,
                                                            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var submitted = submitAttemptUseCase.execute(new SubmitEvaluationAttemptCommand(
                request.evaluationId(), studentId, request.attemptId(),
                request.answers(), request.selectedOptionByQuestionId()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EvaluationAttemptResponse.sanitizedFromDomain(submitted));
    }

    @PutMapping("/{attemptId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Grade or override score for an evaluation attempt")
    public ResponseEntity<EvaluationAttemptResponse> grade(@PathVariable UUID attemptId,
                                                           @Valid @RequestBody GradeEvaluationAttemptRequest request) {
        var graded = gradeAttemptUseCase.execute(
                attemptId, request.score(), request.correctCount(), request.totalCount());
        return ResponseEntity.ok(EvaluationAttemptResponse.fromDomain(graded));
    }

    @PatchMapping("/{attemptId}/grade-question")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Grade an individual question of a submitted evaluation attempt and recalculate normalized score")
    public ResponseEntity<EvaluationAttemptResponse> gradeQuestion(@PathVariable UUID attemptId,
                                                                   @Valid @RequestBody GradeEvaluationQuestionRequest request) {
        var graded = gradeQuestionUseCase.execute(new GradeEvaluationQuestionCommand(
                attemptId, request.questionId(), request.correct(), request.pointsEarned()
        ));
        return ResponseEntity.ok(EvaluationAttemptResponse.fromDomain(graded));
    }

    @DeleteMapping("/{attemptId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Delete an evaluation attempt")
    public ResponseEntity<Void> delete(@PathVariable UUID attemptId) {
        deleteAttemptUseCase.execute(attemptId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/evaluation/{evaluationId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List all attempts for an evaluation")
    public ResponseEntity<List<EvaluationAttemptResponse>> listByEvaluation(@PathVariable UUID evaluationId) {
        return ResponseEntity.ok(listEvaluationAttemptsUseCase.execute(evaluationId)
                .stream().map(v -> EvaluationAttemptResponse.fromView(v, false)).toList());
    }

    @GetMapping("/evaluation/{evaluationId}/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List authenticated student's attempts for an evaluation")
    public ResponseEntity<List<EvaluationAttemptResponse>> listMine(@PathVariable UUID evaluationId,
                                                                    Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listStudentEvaluationAttemptsUseCase
                .execute(evaluationId, requester.userId(), requester)
                .stream().map(v -> EvaluationAttemptResponse.fromView(v, true)).toList());
    }

    @GetMapping("/evaluation/{evaluationId}/student/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN', 'STUDENT')")
    @Operation(summary = "List a student's attempts for an evaluation (students restricted to their own ID)")
    public ResponseEntity<List<EvaluationAttemptResponse>> listByStudent(@PathVariable UUID evaluationId,
                                                                         @PathVariable UUID studentId,
                                                                         Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        boolean sanitize = requester.isStudent();
        return ResponseEntity.ok(listStudentEvaluationAttemptsUseCase
                .execute(evaluationId, studentId, requester)
                .stream().map(v -> EvaluationAttemptResponse.fromView(v, sanitize)).toList());
    }

    @GetMapping("/evaluation/{evaluationId}/student/{studentId}/summary")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN', 'STUDENT')")
    @Operation(summary = "Get student score summary (best, average, pass status) for an evaluation")
    public ResponseEntity<StudentEvaluationSummaryView> getSummary(@PathVariable UUID evaluationId,
                                                                   @PathVariable UUID studentId,
                                                                   Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(getStudentEvaluationSummaryUseCase.execute(evaluationId, studentId, requester));
    }

    @GetMapping("/{attemptId}/review")
    @Operation(summary = "Review an evaluation attempt (students restricted to own attempt after closing date)")
    public ResponseEntity<EvaluationAttemptReviewView> review(@PathVariable UUID attemptId,
                                                              Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(reviewEvaluationAttemptUseCase.execute(attemptId, requester));
    }
}
