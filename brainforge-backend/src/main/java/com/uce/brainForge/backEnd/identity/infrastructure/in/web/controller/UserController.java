package com.uce.brainForge.backEnd.identity.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.dto.AdminUpdateUserCommand;
import com.uce.brainForge.backEnd.identity.application.command.dto.RegisterUserCommand;
import com.uce.brainForge.backEnd.identity.application.command.dto.UpdateUserPrivilegesCommand;
import com.uce.brainForge.backEnd.identity.application.command.dto.UpdateUserProfileCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.AdminUpdateUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ChangeUserPasswordUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.DeleteUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RegisterUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.UpdateUserPrivilegesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.UpdateUserProfileUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetAuthorizedUserByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.ListUsersUseCase;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.AdminCreateUserRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.AdminUpdateUserRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.ChangePasswordRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.UpdatePrivilegesRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.UpdateProfileRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response.UserResponse;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User profile, directory search, provisioning, and privilege administration")
public class UserController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AdminUpdateUserUseCase adminUpdateUserUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final ChangeUserPasswordUseCase changeUserPasswordUseCase;
    private final UpdateUserPrivilegesUseCase updateUserPrivilegesUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final GetAuthorizedUserByIdUseCase getAuthorizedUserByIdUseCase;
    private final ListUsersUseCase listUsersUseCase;
    private final SecurityUtils securityUtils;

    public UserController(RegisterUserUseCase registerUserUseCase,
                          AdminUpdateUserUseCase adminUpdateUserUseCase,
                          UpdateUserProfileUseCase updateUserProfileUseCase,
                          ChangeUserPasswordUseCase changeUserPasswordUseCase,
                          UpdateUserPrivilegesUseCase updateUserPrivilegesUseCase,
                          DeleteUserUseCase deleteUserUseCase,
                          GetUserByIdUseCase getUserByIdUseCase,
                          GetAuthorizedUserByIdUseCase getAuthorizedUserByIdUseCase,
                          ListUsersUseCase listUsersUseCase,
                          SecurityUtils securityUtils) {
        this.registerUserUseCase = registerUserUseCase;
        this.adminUpdateUserUseCase = adminUpdateUserUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
        this.changeUserPasswordUseCase = changeUserPasswordUseCase;
        this.updateUserPrivilegesUseCase = updateUserPrivilegesUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.getUserByIdUseCase = getUserByIdUseCase;
        this.getAuthorizedUserByIdUseCase = getAuthorizedUserByIdUseCase;
        this.listUsersUseCase = listUsersUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/me")
    @Operation(summary = "Get authenticated user's profile")
    public ResponseEntity<UserResponse> getMe(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(UserResponse.fromView(getUserByIdUseCase.execute(userId)));
    }

    @PutMapping("/me")
    @Operation(summary = "Update authenticated user's profile")
    public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UpdateProfileRequest request,
                                                 Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        var updated = updateUserProfileUseCase.execute(new UpdateUserProfileCommand(
                userId, request.fullName(), request.institutionId(), request.departmentId(),
                request.fotoPerfil(), request.birthDate(), request.gender()
        ));
        return ResponseEntity.ok(UserResponse.fromDomain(updated));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Change authenticated user's password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                               Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        changeUserPasswordUseCase.execute(userId, request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Search and list users (professors are restricted to students only)")
    public ResponseEntity<PageResult<UserResponse>> listUsers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var result = listUsersUseCase.execute(q, role, active, PageQuery.of(page, size), requester)
                .map(UserResponse::fromView);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user by ID (self, professor viewing student, or admin)")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id, Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(UserResponse.fromView(getAuthorizedUserByIdUseCase.execute(id, requester)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Provision a new user account with any role (admin only)")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody AdminCreateUserRequest request) {
        var created = registerUserUseCase.execute(new RegisterUserCommand(
                request.email(),
                request.password(),
                request.fullName(),
                request.role(),
                request.institutionId(),
                request.departmentId(),
                request.fotoPerfil(),
                request.birthDate(),
                request.gender(),
                Boolean.TRUE.equals(request.emailVerified()),
                Boolean.TRUE.equals(request.passwordChangeRequired())
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update any user's profile, organization, role, or status (admin only)")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID id,
                                                   @Valid @RequestBody AdminUpdateUserRequest request) {
        var updated = adminUpdateUserUseCase.execute(new AdminUpdateUserCommand(
                id, request.fullName(), request.role(), request.institutionId(), request.departmentId(),
                request.fotoPerfil(), request.birthDate(), request.gender(), request.active()
        ));
        return ResponseEntity.ok(UserResponse.fromDomain(updated));
    }

    @PatchMapping("/{id}/privileges")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user role and/or active status (admin only)")
    public ResponseEntity<UserResponse> updatePrivileges(@PathVariable UUID id,
                                                         @Valid @RequestBody UpdatePrivilegesRequest request) {
        var updated = updateUserPrivilegesUseCase.execute(new UpdateUserPrivilegesCommand(
                id, request.role(), request.active()
        ));
        return ResponseEntity.ok(UserResponse.fromDomain(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a user account (admin only)")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id, Authentication authentication) {
        UUID requesterId = securityUtils.requireUserId(authentication);
        deleteUserUseCase.execute(id, requesterId);
        return ResponseEntity.noContent().build();
    }
}
