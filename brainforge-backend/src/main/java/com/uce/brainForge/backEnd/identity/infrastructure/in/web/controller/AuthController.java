package com.uce.brainForge.backEnd.identity.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.dto.RegisterUserCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LoginUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LogoutAllSessionsUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LogoutUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RefreshTokenUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RegisterUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RequestPasswordResetUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ResendVerificationOtpUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ResetPasswordUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.VerifyEmailOtpUseCase;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.EmailRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.LoginRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.RefreshTokenRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.RegisterRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.ResetPasswordRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request.VerifyOtpRequest;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response.AuthTokensResponse;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response.MessageResponse;
import com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, JWT login/refresh/logout, OTP verification, and password recovery")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final LogoutAllSessionsUseCase logoutAllSessionsUseCase;
    private final VerifyEmailOtpUseCase verifyEmailOtpUseCase;
    private final ResendVerificationOtpUseCase resendVerificationOtpUseCase;
    private final RequestPasswordResetUseCase requestPasswordResetUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    private final SecurityUtils securityUtils;

    public AuthController(RegisterUserUseCase registerUserUseCase,
                          LoginUseCase loginUseCase,
                          RefreshTokenUseCase refreshTokenUseCase,
                          LogoutUseCase logoutUseCase,
                          LogoutAllSessionsUseCase logoutAllSessionsUseCase,
                          VerifyEmailOtpUseCase verifyEmailOtpUseCase,
                          ResendVerificationOtpUseCase resendVerificationOtpUseCase,
                          RequestPasswordResetUseCase requestPasswordResetUseCase,
                          ResetPasswordUseCase resetPasswordUseCase,
                          SecurityUtils securityUtils) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
        this.logoutAllSessionsUseCase = logoutAllSessionsUseCase;
        this.verifyEmailOtpUseCase = verifyEmailOtpUseCase;
        this.resendVerificationOtpUseCase = resendVerificationOtpUseCase;
        this.requestPasswordResetUseCase = requestPasswordResetUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new student account")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        var user = registerUserUseCase.execute(new RegisterUserCommand(
                request.email(), request.password(), request.fullName(),
                UserRole.STUDENT, request.institutionId(), request.departmentId(),
                request.fotoPerfil(), request.birthDate(), request.gender(),
                false, false
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.fromDomain(user));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate with email and password")
    public ResponseEntity<AuthTokensResponse> login(@Valid @RequestBody LoginRequest request) {
        var result = loginUseCase.execute(request.email(), request.password());
        return ResponseEntity.ok(AuthTokensResponse.fromResult(result));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue a new access token")
    public ResponseEntity<AuthTokensResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        var result = refreshTokenUseCase.execute(request.refreshToken());
        return ResponseEntity.ok(AuthTokensResponse.fromResult(result));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke current refresh token family")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        logoutUseCase.execute(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Revoke all active sessions for the authenticated user")
    public ResponseEntity<Void> logoutAll(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        logoutAllSessionsUseCase.execute(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/otp/verify")
    @Operation(summary = "Verify email address using a 6-digit OTP code")
    public ResponseEntity<MessageResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        verifyEmailOtpUseCase.execute(request.email(), request.code());
        return ResponseEntity.ok(new MessageResponse("Email verified successfully"));
    }

    @PostMapping("/otp/resend")
    @Operation(summary = "Resend email verification OTP code")
    public ResponseEntity<MessageResponse> resendOtp(@Valid @RequestBody EmailRequest request) {
        resendVerificationOtpUseCase.execute(request.email());
        return ResponseEntity.ok(new MessageResponse("Verification code sent"));
    }

    @PostMapping("/password/forgot")
    @Operation(summary = "Request a password reset OTP code")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody EmailRequest request) {
        requestPasswordResetUseCase.execute(request.email());
        return ResponseEntity.ok(new MessageResponse("If an active account exists, a password reset code has been sent"));
    }

    @PostMapping("/password/reset")
    @Operation(summary = "Reset password using OTP code")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        resetPasswordUseCase.execute(request.email(), request.code(), request.newPassword());
        return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
    }
}
