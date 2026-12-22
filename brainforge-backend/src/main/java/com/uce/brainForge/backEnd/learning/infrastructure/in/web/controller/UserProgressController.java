package com.uce.brainForge.backEnd.learning.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.learning.application.command.dto.UpsertUserProgressCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeleteUserProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpsertUserProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivityProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentProgressUseCase;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.UpsertUserProgressRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response.UserProgressResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/progress")
@Tag(name = "User Progress", description = "Student learning progress tracking per activity")
public class UserProgressController {

    private final UpsertUserProgressUseCase upsertUserProgressUseCase;
    private final DeleteUserProgressUseCase deleteUserProgressUseCase;
    private final ListStudentProgressUseCase listStudentProgressUseCase;
    private final ListActivityProgressUseCase listActivityProgressUseCase;
    private final SecurityUtils securityUtils;

    public UserProgressController(UpsertUserProgressUseCase upsertUserProgressUseCase,
                                  DeleteUserProgressUseCase deleteUserProgressUseCase,
                                  ListStudentProgressUseCase listStudentProgressUseCase,
                                  ListActivityProgressUseCase listActivityProgressUseCase,
                                  SecurityUtils securityUtils) {
        this.upsertUserProgressUseCase = upsertUserProgressUseCase;
        this.deleteUserProgressUseCase = deleteUserProgressUseCase;
        this.listStudentProgressUseCase = listStudentProgressUseCase;
        this.listActivityProgressUseCase = listActivityProgressUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List authenticated student's progress")
    public ResponseEntity<List<UserProgressResponse>> listMine(
            @RequestParam(required = false) UUID activityId,
            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentProgressUseCase.execute(studentId, activityId)
                .stream().map(UserProgressResponse::fromView).toList());
    }

    @PutMapping("/me/activities/{activityId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Upsert authenticated student's progress for an activity")
    public ResponseEntity<UserProgressResponse> upsertMine(@PathVariable UUID activityId,
                                                           @Valid @RequestBody UpsertUserProgressRequest request,
                                                           Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var saved = upsertUserProgressUseCase.execute(new UpsertUserProgressCommand(
                studentId, activityId, request.progressPct(), request.status()
        ));
        return ResponseEntity.ok(UserProgressResponse.fromDomain(saved));
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List all activity progress for a student")
    public ResponseEntity<List<UserProgressResponse>> listByStudent(@PathVariable UUID studentId) {
        return ResponseEntity.ok(listStudentProgressUseCase.execute(studentId, null)
                .stream().map(UserProgressResponse::fromView).toList());
    }

    @GetMapping("/activities/{activityId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List all student progress for an activity")
    public ResponseEntity<List<UserProgressResponse>> listByActivity(@PathVariable UUID activityId) {
        return ResponseEntity.ok(listActivityProgressUseCase.execute(activityId)
                .stream().map(UserProgressResponse::fromView).toList());
    }

    @DeleteMapping("/{progressId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a progress record (admin only)")
    public ResponseEntity<Void> delete(@PathVariable UUID progressId) {
        deleteUserProgressUseCase.execute(progressId);
        return ResponseEntity.noContent().build();
    }
}
