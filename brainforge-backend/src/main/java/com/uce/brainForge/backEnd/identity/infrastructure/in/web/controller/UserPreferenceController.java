package com.uce.brainForge.backEnd.identity.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.identity.application.command.port.in.DeleteUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.MergeUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ReplaceUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.UserPreferenceRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response.UserPreferenceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/preferences")
@Tag(name = "User Preferences", description = "Authenticated user's JSON preferences")
public class UserPreferenceController {

    private final ReplaceUserPreferencesUseCase replaceUserPreferencesUseCase;
    private final MergeUserPreferencesUseCase mergeUserPreferencesUseCase;
    private final DeleteUserPreferencesUseCase deleteUserPreferencesUseCase;
    private final GetUserPreferencesUseCase getUserPreferencesUseCase;
    private final SecurityUtils securityUtils;

    public UserPreferenceController(ReplaceUserPreferencesUseCase replaceUserPreferencesUseCase,
                                    MergeUserPreferencesUseCase mergeUserPreferencesUseCase,
                                    DeleteUserPreferencesUseCase deleteUserPreferencesUseCase,
                                    GetUserPreferencesUseCase getUserPreferencesUseCase,
                                    SecurityUtils securityUtils) {
        this.replaceUserPreferencesUseCase = replaceUserPreferencesUseCase;
        this.mergeUserPreferencesUseCase = mergeUserPreferencesUseCase;
        this.deleteUserPreferencesUseCase = deleteUserPreferencesUseCase;
        this.getUserPreferencesUseCase = getUserPreferencesUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @Operation(summary = "Get authenticated user's preferences")
    public ResponseEntity<UserPreferenceResponse> getPreferences(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(UserPreferenceResponse.fromView(getUserPreferencesUseCase.execute(userId)));
    }

    @PutMapping
    @Operation(summary = "Replace authenticated user's preferences")
    public ResponseEntity<UserPreferenceResponse> replacePreferences(@Valid @RequestBody UserPreferenceRequest request,
                                                                     Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        var saved = replaceUserPreferencesUseCase.execute(userId, request.preferences());
        return ResponseEntity.ok(UserPreferenceResponse.fromDomain(saved));
    }

    @PatchMapping
    @Operation(summary = "Merge keys into authenticated user's preferences")
    public ResponseEntity<UserPreferenceResponse> mergePreferences(@Valid @RequestBody UserPreferenceRequest request,
                                                                   Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        var saved = mergeUserPreferencesUseCase.execute(userId, request.preferences());
        return ResponseEntity.ok(UserPreferenceResponse.fromDomain(saved));
    }

    @DeleteMapping
    @Operation(summary = "Clear authenticated user's preferences")
    public ResponseEntity<Void> deletePreferences(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        deleteUserPreferencesUseCase.execute(userId);
        return ResponseEntity.noContent().build();
    }
}
