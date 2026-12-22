package com.uce.brainForge.backEnd.learning.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.learning.application.command.dto.SetPracticeAccessCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.RevokePracticeAccessByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SetStudentPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.query.dto.StudentPracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.CheckPracticeEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.PracticeAccessActionRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response.PracticeAccessCheckResponse;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response.PracticeAccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api")
@Tag(name = "Practice Access", description = "Practice access control and student_practice_access view queries")
public class PracticeAccessController {

    private final SetStudentPracticeAccessUseCase setStudentPracticeAccessUseCase;
    private final RevokePracticeAccessByIdUseCase revokePracticeAccessByIdUseCase;
    private final ListPracticeAccessUseCase listPracticeAccessUseCase;
    private final CheckPracticeEnabledForStudentUseCase checkPracticeEnabledForStudentUseCase;
    private final ListStudentPracticeAccessUseCase listStudentPracticeAccessUseCase;
    private final SecurityUtils securityUtils;

    public PracticeAccessController(SetStudentPracticeAccessUseCase setStudentPracticeAccessUseCase,
                                    RevokePracticeAccessByIdUseCase revokePracticeAccessByIdUseCase,
                                    ListPracticeAccessUseCase listPracticeAccessUseCase,
                                    CheckPracticeEnabledForStudentUseCase checkPracticeEnabledForStudentUseCase,
                                    ListStudentPracticeAccessUseCase listStudentPracticeAccessUseCase,
                                    SecurityUtils securityUtils) {
        this.setStudentPracticeAccessUseCase = setStudentPracticeAccessUseCase;
        this.revokePracticeAccessByIdUseCase = revokePracticeAccessByIdUseCase;
        this.listPracticeAccessUseCase = listPracticeAccessUseCase;
        this.checkPracticeEnabledForStudentUseCase = checkPracticeEnabledForStudentUseCase;
        this.listStudentPracticeAccessUseCase = listStudentPracticeAccessUseCase;
        this.securityUtils = securityUtils;
    }

    @PutMapping("/practices/{practiceId}/access/students/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Grant or revoke practice access for a student")
    public ResponseEntity<PracticeAccessResponse> setStudentAccess(
            @PathVariable UUID practiceId,
            @PathVariable UUID studentId,
            @RequestBody(required = false) PracticeAccessActionRequest request,
            Authentication authentication) {
        UUID actorId = securityUtils.requireUserId(authentication);
        boolean enabled = request == null || request.enabled() == null || request.enabled();
        var saved = setStudentPracticeAccessUseCase.execute(new SetPracticeAccessCommand(
                practiceId, studentId, enabled, actorId,
                request != null ? request.expiresAt() : null,
                request != null ? request.notes() : null
        ));
        return ResponseEntity.ok(PracticeAccessResponse.fromDomain(saved));
    }

    @DeleteMapping("/practices/access/{accessId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Revoke a practice access record by ID")
    public ResponseEntity<Void> revokeById(@PathVariable UUID accessId, Authentication authentication) {
        UUID actorId = securityUtils.requireUserId(authentication);
        revokePracticeAccessByIdUseCase.execute(accessId, actorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/practices/{practiceId}/access")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List access records for a practice")
    public ResponseEntity<List<PracticeAccessResponse>> listByPractice(@PathVariable UUID practiceId) {
        return ResponseEntity.ok(listPracticeAccessUseCase.execute(practiceId)
                .stream().map(PracticeAccessResponse::fromView).toList());
    }

    @GetMapping("/practices/{practiceId}/access/check")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Check whether a practice is currently enabled for the authenticated student")
    public ResponseEntity<PracticeAccessCheckResponse> checkAccess(@PathVariable UUID practiceId,
                                                                   Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(new PracticeAccessCheckResponse(
                checkPracticeEnabledForStudentUseCase.execute(practiceId, studentId)));
    }

    @GetMapping("/students/me/practice-access")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List authenticated student's practice access (backed by student_practice_access view)")
    public ResponseEntity<List<StudentPracticeAccessView>> listMyPracticeAccess(
            @RequestParam(required = false) UUID moduleId,
            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentPracticeAccessUseCase.execute(studentId, moduleId));
    }
}
