package com.uce.brainForge.backEnd.courses.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.GrantModuleAccessToCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.RevokeModuleAccessFromCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.SetStudentModuleAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.query.dto.ModuleStudentStatusView;
import com.uce.brainForge.backEnd.courses.application.query.dto.StudentModuleAccessView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckModuleEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListModuleStudentStatusesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListStudentModuleAccessUseCase;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request.ModuleAccessActionRequest;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response.AccessCheckResponse;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response.ModuleAccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api")
@Tag(name = "Module Access", description = "Student module access control and student_module_access view queries")
public class ModuleAccessController {

    private final SetStudentModuleAccessUseCase setStudentModuleAccessUseCase;
    private final GrantModuleAccessToCourseUseCase grantModuleAccessToCourseUseCase;
    private final RevokeModuleAccessFromCourseUseCase revokeModuleAccessFromCourseUseCase;
    private final ListModuleStudentStatusesUseCase listModuleStudentStatusesUseCase;
    private final ListStudentModuleAccessUseCase listStudentModuleAccessUseCase;
    private final CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase;
    private final SecurityUtils securityUtils;

    public ModuleAccessController(SetStudentModuleAccessUseCase setStudentModuleAccessUseCase,
                                  GrantModuleAccessToCourseUseCase grantModuleAccessToCourseUseCase,
                                  RevokeModuleAccessFromCourseUseCase revokeModuleAccessFromCourseUseCase,
                                  ListModuleStudentStatusesUseCase listModuleStudentStatusesUseCase,
                                  ListStudentModuleAccessUseCase listStudentModuleAccessUseCase,
                                  CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase,
                                  SecurityUtils securityUtils) {
        this.setStudentModuleAccessUseCase = setStudentModuleAccessUseCase;
        this.grantModuleAccessToCourseUseCase = grantModuleAccessToCourseUseCase;
        this.revokeModuleAccessFromCourseUseCase = revokeModuleAccessFromCourseUseCase;
        this.listModuleStudentStatusesUseCase = listModuleStudentStatusesUseCase;
        this.listStudentModuleAccessUseCase = listStudentModuleAccessUseCase;
        this.checkModuleEnabledForStudentUseCase = checkModuleEnabledForStudentUseCase;
        this.securityUtils = securityUtils;
    }

    @PutMapping("/courses/{courseId}/modules/{moduleId}/access/students/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Grant or revoke module access for a single student")
    public ResponseEntity<ModuleAccessResponse> setStudentAccess(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @PathVariable UUID studentId,
            @RequestBody(required = false) ModuleAccessActionRequest request,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        boolean enabled = request == null || request.enabled() == null || request.enabled();
        var result = setStudentModuleAccessUseCase.execute(new SetModuleAccessCommand(
                courseId, moduleId, studentId, enabled,
                request != null ? request.expiresAt() : null,
                request != null ? request.notes() : null,
                requester
        ));
        return ResponseEntity.ok(ModuleAccessResponse.fromDomain(result));
    }

    @PostMapping("/courses/{courseId}/modules/{moduleId}/access/grant-all")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Grant module access to all enrolled students of a course")
    public ResponseEntity<List<ModuleAccessResponse>> grantAll(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @RequestBody(required = false) ModuleAccessActionRequest request,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var accesses = grantModuleAccessToCourseUseCase.execute(new SetModuleAccessCommand(
                courseId, moduleId, null, true,
                request != null ? request.expiresAt() : null,
                request != null ? request.notes() : null,
                requester
        ));
        return ResponseEntity.ok(accesses.stream().map(ModuleAccessResponse::fromDomain).toList());
    }

    @PostMapping("/courses/{courseId}/modules/{moduleId}/access/revoke-all")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Revoke module access from all enrolled students of a course")
    public ResponseEntity<List<ModuleAccessResponse>> revokeAll(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @RequestBody(required = false) ModuleAccessActionRequest request,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var accesses = revokeModuleAccessFromCourseUseCase.execute(new SetModuleAccessCommand(
                courseId, moduleId, null, false,
                null,
                request != null ? request.notes() : null,
                requester
        ));
        return ResponseEntity.ok(accesses.stream().map(ModuleAccessResponse::fromDomain).toList());
    }

    @GetMapping("/courses/{courseId}/modules/{moduleId}/access/status")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List module access status for all enrolled students (paginated)")
    public ResponseEntity<PageResult<ModuleStudentStatusView>> listStatuses(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listModuleStudentStatusesUseCase.execute(
                courseId, moduleId, requester, PageQuery.of(page, size)));
    }

    @GetMapping("/students/me/module-access")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List authenticated student's module access (backed by student_module_access view)")
    public ResponseEntity<List<StudentModuleAccessView>> listMyModuleAccess(
            @RequestParam(required = false) UUID courseId,
            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentModuleAccessUseCase.execute(studentId, courseId));
    }

    @GetMapping("/course-modules/{moduleId}/access/check")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Check whether a module is currently enabled for the authenticated student")
    public ResponseEntity<AccessCheckResponse> checkModuleAccess(@PathVariable UUID moduleId, Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(new AccessCheckResponse(
                checkModuleEnabledForStudentUseCase.execute(moduleId, studentId)));
    }
}
