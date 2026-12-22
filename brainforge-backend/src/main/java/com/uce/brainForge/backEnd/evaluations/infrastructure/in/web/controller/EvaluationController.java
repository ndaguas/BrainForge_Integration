package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.CreateEvaluationCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.UpdateEvaluationCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.CreateEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.ImportEvaluationQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.AccessEvaluationByCodeUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetEvaluationByIdUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetStudentEvaluationViewUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationsByModuleUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationsFilteredUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListStudentEvaluationsByModuleUseCase;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.AccessEvaluationRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.CreateEvaluationRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.UpdateEvaluationRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.response.EvaluationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/evaluations")
@Tag(name = "Evaluations", description = "Evaluations management, secure student views, and question file import")
public class EvaluationController {

    private final CreateEvaluationUseCase createEvaluationUseCase;
    private final UpdateEvaluationUseCase updateEvaluationUseCase;
    private final DeleteEvaluationUseCase deleteEvaluationUseCase;
    private final ImportEvaluationQuestionsUseCase importEvaluationQuestionsUseCase;
    private final ListEvaluationsByModuleUseCase listEvaluationsByModuleUseCase;
    private final ListEvaluationsFilteredUseCase listEvaluationsFilteredUseCase;
    private final ListStudentEvaluationsByModuleUseCase listStudentEvaluationsByModuleUseCase;
    private final GetEvaluationByIdUseCase getEvaluationByIdUseCase;
    private final GetStudentEvaluationViewUseCase getStudentEvaluationViewUseCase;
    private final AccessEvaluationByCodeUseCase accessEvaluationByCodeUseCase;
    private final SecurityUtils securityUtils;

    public EvaluationController(CreateEvaluationUseCase createEvaluationUseCase,
                                UpdateEvaluationUseCase updateEvaluationUseCase,
                                DeleteEvaluationUseCase deleteEvaluationUseCase,
                                ImportEvaluationQuestionsUseCase importEvaluationQuestionsUseCase,
                                ListEvaluationsByModuleUseCase listEvaluationsByModuleUseCase,
                                ListEvaluationsFilteredUseCase listEvaluationsFilteredUseCase,
                                ListStudentEvaluationsByModuleUseCase listStudentEvaluationsByModuleUseCase,
                                GetEvaluationByIdUseCase getEvaluationByIdUseCase,
                                GetStudentEvaluationViewUseCase getStudentEvaluationViewUseCase,
                                AccessEvaluationByCodeUseCase accessEvaluationByCodeUseCase,
                                SecurityUtils securityUtils) {
        this.createEvaluationUseCase = createEvaluationUseCase;
        this.updateEvaluationUseCase = updateEvaluationUseCase;
        this.deleteEvaluationUseCase = deleteEvaluationUseCase;
        this.importEvaluationQuestionsUseCase = importEvaluationQuestionsUseCase;
        this.listEvaluationsByModuleUseCase = listEvaluationsByModuleUseCase;
        this.listEvaluationsFilteredUseCase = listEvaluationsFilteredUseCase;
        this.listStudentEvaluationsByModuleUseCase = listStudentEvaluationsByModuleUseCase;
        this.getEvaluationByIdUseCase = getEvaluationByIdUseCase;
        this.getStudentEvaluationViewUseCase = getStudentEvaluationViewUseCase;
        this.accessEvaluationByCodeUseCase = accessEvaluationByCodeUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List and filter evaluations across modules/courses (paginated)")
    public ResponseEntity<PageResult<EvaluationResponse>> listFiltered(
            @RequestParam(required = false) UUID moduleId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listEvaluationsFilteredUseCase
                .execute(moduleId, courseId, active, q, PageQuery.of(page, size))
                .map(EvaluationResponse::fromView));
    }

    @GetMapping("/module/{moduleId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List full evaluations for a module (professor/admin only)")
    public ResponseEntity<List<EvaluationResponse>> listByModule(@PathVariable UUID moduleId) {
        return ResponseEntity.ok(listEvaluationsByModuleUseCase.execute(moduleId)
                .stream().map(EvaluationResponse::fromView).toList());
    }

    @GetMapping("/module/{moduleId}/student-view")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List sanitized evaluations of a module for the authenticated student")
    public ResponseEntity<List<StudentEvaluationView>> listByModuleForStudent(@PathVariable UUID moduleId,
                                                                              Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentEvaluationsByModuleUseCase.execute(moduleId, studentId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Get full evaluation by ID (professor/admin only)")
    public ResponseEntity<EvaluationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(EvaluationResponse.fromView(getEvaluationByIdUseCase.execute(id)));
    }

    @GetMapping("/{id}/student-view")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get sanitized evaluation view for the authenticated student")
    public ResponseEntity<StudentEvaluationView> getStudentView(@PathVariable UUID id, Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(getStudentEvaluationViewUseCase.execute(id, studentId));
    }

    @PostMapping("/access")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Validate evaluation code/accessCode/pinCode and return sanitized student view")
    public ResponseEntity<StudentEvaluationView> accessByCode(@Valid @RequestBody AccessEvaluationRequest request,
                                                              Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(accessEvaluationByCodeUseCase.execute(
                request.code(), request.accessCode(), request.pinCode(), studentId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Create an evaluation")
    public ResponseEntity<EvaluationResponse> create(@Valid @RequestBody CreateEvaluationRequest request,
                                                     Authentication authentication) {
        UUID creatorId = securityUtils.requireUserId(authentication);
        var created = createEvaluationUseCase.execute(new CreateEvaluationCommand(
                request.moduleId(), request.title(), request.instructions(), request.questions(),
                request.passingScore(), request.lockLabels(), creatorId, request.maxAttempts(),
                request.durationMinutes(), request.code(), request.accessCode(),
                request.requireAccessCode(), request.pinCode(), request.closingDate()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(EvaluationResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Update an evaluation")
    public ResponseEntity<EvaluationResponse> update(@PathVariable UUID id,
                                                     @Valid @RequestBody UpdateEvaluationRequest request) {
        var updated = updateEvaluationUseCase.execute(new UpdateEvaluationCommand(
                id, request.title(), request.instructions(), request.questions(),
                request.passingScore(), request.lockLabels(), request.active(),
                request.maxAttempts(), request.durationMinutes(), request.code(),
                request.accessCode(), request.requireAccessCode(), request.pinCode(),
                request.closingDate()
        ));
        return ResponseEntity.ok(EvaluationResponse.fromDomain(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Delete an evaluation")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteEvaluationUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/questions/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Import evaluation questions from a CSV or JSON file (bumps revision & syncs normalized tables)")
    public ResponseEntity<EvaluationResponse> importQuestions(@PathVariable UUID id,
                                                              @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("EMPTY_FILE", "Uploaded file must not be empty");
        }
        String filename = file.getOriginalFilename();
        try (var inputStream = file.getInputStream()) {
            var updated = importEvaluationQuestionsUseCase.execute(id, inputStream, filename);
            return ResponseEntity.ok(EvaluationResponse.fromDomain(updated));
        } catch (IOException ex) {
            throw new BusinessRuleException("FILE_READ_ERROR", "Unable to read uploaded file");
        }
    }

    @GetMapping("/templates/csv")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Download CSV template for evaluation questions")
    public ResponseEntity<byte[]> downloadCsvTemplate() {
        String csv = "prompt,options,correctAnswer,points,justification\n"
                + "\"Which capital belongs to Ecuador?\",\"Quito;Guayaquil;Cuenca\",\"Quito\",1.00,\"Quito is the capital of Ecuador.\"\n";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=evaluation-questions-template.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/templates/json")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Download JSON template for evaluation questions")
    public ResponseEntity<byte[]> downloadJsonTemplate() {
        String json = """
                [
                  {
                    "questionKey": "q_1",
                    "prompt": "Which capital belongs to Ecuador?",
                    "points": 1.00,
                    "options": [
                      { "optionKey": "A", "optionText": "Quito", "isCorrect": true },
                      { "optionKey": "B", "optionText": "Guayaquil", "isCorrect": false },
                      { "optionKey": "C", "optionText": "Cuenca", "isCorrect": false }
                    ],
                    "justification": "Quito is the capital of Ecuador."
                  }
                ]
                """;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=evaluation-questions-template.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json.getBytes(StandardCharsets.UTF_8));
    }
}
