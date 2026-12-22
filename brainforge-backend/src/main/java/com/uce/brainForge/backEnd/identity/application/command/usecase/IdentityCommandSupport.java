package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.CodeGenerator;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.domain.model.Otp;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;

import java.util.UUID;

final class IdentityCommandSupport {

    static final int OTP_LENGTH = 6;
    static final int OTP_EXPIRATION_MINUTES = 10;

    private IdentityCommandSupport() {
    }

    static void issueAndSendOtp(User user,
                                OtpPurpose purpose,
                                OtpRepository otpRepository,
                                PasswordHasher passwordHasher,
                                EmailSender emailSender) {
        otpRepository.invalidateActiveByUserIdAndPurpose(user.getId(), purpose);
        String rawCode = CodeGenerator.generateNumericOtp(OTP_LENGTH);
        Otp otp = Otp.createNew(user.getId(), passwordHasher.encode(rawCode), purpose, OTP_EXPIRATION_MINUTES);
        otpRepository.save(otp);
        emailSender.sendOtpVerification(user.getEmail().value(), user.getFullName(), rawCode, OTP_EXPIRATION_MINUTES);
    }

    static void validateAndConsumeOtp(UUID userId,
                                      OtpPurpose purpose,
                                      String rawCode,
                                      OtpRepository otpRepository,
                                      PasswordHasher passwordHasher) {
        Otp otp = otpRepository.findLatestActive(userId, purpose)
                .orElseThrow(() -> new BusinessRuleException("OTP_NOT_FOUND", "No active verification code found"));

        if (otp.isExpired()) {
            otpRepository.save(otp.markAsUsed());
            throw new BusinessRuleException("OTP_EXPIRED", "Verification code has expired");
        }
        if (otp.isMaxAttemptsExceeded()) {
            otpRepository.save(otp.markAsUsed());
            throw new BusinessRuleException("OTP_MAX_ATTEMPTS", "Maximum verification attempts exceeded; request a new code");
        }
        if (rawCode == null || !passwordHasher.matches(rawCode.trim(), otp.getCodeHash())) {
            Otp failed = otpRepository.save(otp.registerFailedAttempt());
            if (failed.isMaxAttemptsExceeded()) {
                throw new BusinessRuleException("OTP_MAX_ATTEMPTS", "Invalid code. Maximum attempts exceeded; request a new code");
            }
            throw new BusinessRuleException("INVALID_OTP", "Invalid verification code");
        }
        otpRepository.save(otp.markAsUsed());
    }

    static void validateOrganizationRefs(UUID institutionId,
                                         UUID departmentId,
                                         OrganizationReferencePort organizationReferencePort) {
        if (institutionId != null && !organizationReferencePort.institutionExists(institutionId)) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + institutionId);
        }
        if (departmentId != null && !organizationReferencePort.departmentExists(departmentId)) {
            throw new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + departmentId);
        }
    }

    static void validatePasswordStrength(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new BusinessRuleException("WEAK_PASSWORD", "Password must be at least 8 characters long");
        }
    }
}
