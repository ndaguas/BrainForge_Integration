package com.uce.brainForge.backEnd.learning.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.command.dto.CreateActivityCommand;
import com.uce.brainForge.backEnd.learning.application.command.dto.UpdateActivityCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.AddActivityQuestionUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.CreateActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeleteActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.ImportActivityQuestionsUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpdateActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetActivityByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetStudentActivityViewUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivitiesByModuleUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivitiesFilteredUseCase;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.CreateActivityRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.UpdateActivityRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response.ActivityResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/activities")
@Tag(name = "Activities", description = "Learning activities management, filtering, and question authoring/import")
public class ActivityController {

    private final CreateActivityUseCase createActivityUseCase;
    private final UpdateActivityUseCase updateActivityUseCase;
    private final DeleteActivityUseCase deleteActivityUseCase;
    private final AddActivityQuestionUseCase addActivityQuestionUseCase;
    private final ImportActivityQuestionsUseCase importActivityQuestionsUseCase;
    private final ListActivitiesFilteredUseCase listActivitiesFilteredUseCase;
    private final ListActivitiesByModuleUseCase listActivitiesByModuleUseCase;
    private final GetActivityByIdUseCase getActivityByIdUseCase;
    private final GetStudentActivityViewUseCase getStudentActivityViewUseCase;
    private final SecurityUtils securityUtils;

    public ActivityController(CreateActivityUseCase createActivityUseCase,
                              UpdateActivityUseCase updateActivityUseCase,
                              DeleteActivityUseCase deleteActivityUseCase,
                              AddActivityQuestionUseCase addActivityQuestionUseCase,
                              ImportActivityQuestionsUseCase importActivityQuestionsUseCase,
                              ListActivitiesFilteredUseCase listActivitiesFilteredUseCase,
                              ListActivitiesByModuleUseCase listActivitiesByModuleUseCase,
                              GetActivityByIdUseCase getActivityByIdUseCase,
                              GetStudentActivityViewUseCase getStudentActivityViewUseCase,
                              SecurityUtils securityUtils) {
        this.createActivityUseCase = createActivityUseCase;
        this.updateActivityUseCase = updateActivityUseCase;
        this.deleteActivityUseCase = deleteActivityUseCase;
        this.addActivityQuestionUseCase = addActivityQuestionUseCase;
        this.importActivityQuestionsUseCase = importActivityQuestionsUseCase;
        this.listActivitiesFilteredUseCase = listActivitiesFilteredUseCase;
        this.listActivitiesByModuleUseCase = listActivitiesByModuleUseCase;
        this.getActivityByIdUseCase = getActivityByIdUseCase;
        this.getStudentActivityViewUseCase = getStudentActivityViewUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List and filter activities across modules/courses (paginated)")
    public ResponseEntity<PageResult<ActivityResponse>> listFiltered(
            @RequestParam(required = false) UUID moduleId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listActivitiesFilteredUseCase
                .execute(moduleId, courseId, active, q, PageQuery.of(page, size))
                .map(ActivityResponse::fromView));
    }

    @GetMapping("/module/{moduleId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List activities of a module ordered by orderIndex (professor/admin)")
    public ResponseEntity<List<ActivityResponse>> listByModule(@PathVariable UUID moduleId) {
        return ResponseEntity.ok(listActivitiesByModuleUseCase.execute(moduleId)
                .stream().map(ActivityResponse::fromView).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Get an activity by ID (professor/admin)")
    public ResponseEntity<ActivityResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ActivityResponse.fromView(getActivityByIdUseCase.execute(id)));
    }

    @GetMapping("/{id}/student-view")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get sanitized student view of an activity (requires active module access)")
    public ResponseEntity<ActivityResponse> getStudentView(@PathVariable UUID id, Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(ActivityResponse.fromView(getStudentActivityViewUseCase.execute(id, studentId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Create an activity")
    public ResponseEntity<ActivityResponse> create(@Valid @RequestBody CreateActivityRequest request) {
        var created = createActivityUseCase.execute(new CreateActivityCommand(
                request.moduleId(), request.title(), request.instructions(), request.questions(),
                request.orderIndex(), request.durationMinutes(), request.closingDate(), request.maxAttempts()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(ActivityResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Update an activity")
    public ResponseEntity<ActivityResponse> update(@PathVariable UUID id,
                                                   @Valid @RequestBody UpdateActivityRequest request) {
        var updated = updateActivityUseCase.execute(new UpdateActivityCommand(
                id, request.title(), request.instructions(), request.questions(),
                request.orderIndex(), request.durationMinutes(), request.closingDate(),
                request.maxAttempts(), request.active()
        ));
        return ResponseEntity.ok(ActivityResponse.fromDomain(updated));
    }

    @PostMapping("/{id}/questions")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Add an individual question to an activity")
    public ResponseEntity<ActivityResponse> addQuestion(@PathVariable UUID id,
                                                        @RequestBody Map<String, Object> question) {
        var updated = addActivityQuestionUseCase.execute(id, question);
        return ResponseEntity.status(HttpStatus.CREATED).body(ActivityResponse.fromDomain(updated));
    }

    @PostMapping(value = "/{id}/questions/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Import activity questions from a CSV or JSON file")
    public ResponseEntity<ActivityResponse> importQuestions(@PathVariable UUID id,
                                                            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("EMPTY_FILE", "Uploaded file must not be empty");
        }
        try (var inputStream = file.getInputStream()) {
            var updated = importActivityQuestionsUseCase.execute(id, inputStream, file.getOriginalFilename());
            return ResponseEntity.ok(ActivityResponse.fromDomain(updated));
        } catch (IOException ex) {
            throw new BusinessRuleException("FILE_READ_ERROR", "Unable to read uploaded file");
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Delete an activity")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteActivityUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
