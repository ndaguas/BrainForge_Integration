package com.uce.brainForge.backEnd.identity.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.identity.application.command.dto.DecideAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.application.command.dto.SubmitAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ApproveAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RejectAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.SubmitAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetAccessRequestByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetMyAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.ListAccessRequestsUseCase;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.DecideAccessRequestBody;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.SubmitAccessRequestBody;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response.AccessRequestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/access-requests")
@Tag(name = "Access Requests", description = "Institutional access request workflow")
public class AccessRequestController {

    private final SubmitAccessRequestUseCase submitAccessRequestUseCase;
    private final ApproveAccessRequestUseCase approveAccessRequestUseCase;
    private final RejectAccessRequestUseCase rejectAccessRequestUseCase;
    private final GetMyAccessRequestUseCase getMyAccessRequestUseCase;
    private final GetAccessRequestByIdUseCase getAccessRequestByIdUseCase;
    private final ListAccessRequestsUseCase listAccessRequestsUseCase;
    private final SecurityUtils securityUtils;

    public AccessRequestController(SubmitAccessRequestUseCase submitAccessRequestUseCase,
                                   ApproveAccessRequestUseCase approveAccessRequestUseCase,
                                   RejectAccessRequestUseCase rejectAccessRequestUseCase,
                                   GetMyAccessRequestUseCase getMyAccessRequestUseCase,
                                   GetAccessRequestByIdUseCase getAccessRequestByIdUseCase,
                                   ListAccessRequestsUseCase listAccessRequestsUseCase,
                                   SecurityUtils securityUtils) {
        this.submitAccessRequestUseCase = submitAccessRequestUseCase;
        this.approveAccessRequestUseCase = approveAccessRequestUseCase;
        this.rejectAccessRequestUseCase = rejectAccessRequestUseCase;
        this.getMyAccessRequestUseCase = getMyAccessRequestUseCase;
        this.getAccessRequestByIdUseCase = getAccessRequestByIdUseCase;
        this.listAccessRequestsUseCase = listAccessRequestsUseCase;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @Operation(summary = "Submit an institutional access request for the authenticated user")
    public ResponseEntity<AccessRequestResponse> submit(@Valid @RequestBody SubmitAccessRequestBody request,
                                                        Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        var created = submitAccessRequestUseCase.execute(new SubmitAccessRequestCommand(
                userId, request.institutionId(), request.departmentId(), request.termsAccepted()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(AccessRequestResponse.fromDomain(created));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the authenticated user's access request")
    public ResponseEntity<AccessRequestResponse> getMine(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(AccessRequestResponse.fromView(getMyAccessRequestUseCase.execute(userId)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List access requests (admin only)")
    public ResponseEntity<PageResult<AccessRequestResponse>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID institutionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = listAccessRequestsUseCase.execute(status, institutionId, PageQuery.of(page, size))
                .map(AccessRequestResponse::fromView);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get an access request by ID (admin only)")
    public ResponseEntity<AccessRequestResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(AccessRequestResponse.fromView(getAccessRequestByIdUseCase.execute(id)));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve an access request (admin only)")
    public ResponseEntity<AccessRequestResponse> approve(@PathVariable UUID id,
                                                         @RequestBody(required = false) DecideAccessRequestBody body,
                                                         Authentication authentication) {
        UUID adminId = securityUtils.requireUserId(authentication);
        String note = body != null ? body.decisionNote() : "";
        var assignRole = body != null ? body.assignRole() : null;
        var approved = approveAccessRequestUseCase.execute(new DecideAccessRequestCommand(id, adminId, note, assignRole));
        return ResponseEntity.ok(AccessRequestResponse.fromDomain(approved));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject an access request (admin only)")
    public ResponseEntity<AccessRequestResponse> reject(@PathVariable UUID id,
                                                        @RequestBody DecideAccessRequestBody body,
                                                        Authentication authentication) {
        UUID adminId = securityUtils.requireUserId(authentication);
        String note = body != null ? body.decisionNote() : null;
        var rejected = rejectAccessRequestUseCase.execute(new DecideAccessRequestCommand(id, adminId, note, null));
        return ResponseEntity.ok(AccessRequestResponse.fromDomain(rejected));
    }
}
