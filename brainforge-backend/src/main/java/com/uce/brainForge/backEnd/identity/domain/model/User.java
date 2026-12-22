package com.uce.brainForge.backEnd.identity.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    private final UUID id;
    private final Email email;
    private final String passwordHash;
    private final String fullName;
    private final UserRole role;
    private final UUID institutionId;
    private final UUID departmentId;
    private final String fotoPerfil;
    private final LocalDate birthDate;
    private final Gender gender;
    private final boolean active;
    private final boolean emailVerified;
    private final boolean passwordChangeRequired;
    private final OffsetDateTime lastLogin;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static User createNew(String rawEmail,
                                 String passwordHash,
                                 String fullName,
                                 UserRole role,
                                 UUID institutionId,
                                 UUID departmentId,
                                 String fotoPerfil,
                                 LocalDate birthDate,
                                 Gender gender,
                                 boolean emailVerified,
                                 boolean passwordChangeRequired) {
        Email validatedEmail = Email.of(rawEmail);
        String validatedName = validateFullName(fullName);
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new BusinessRuleException("INVALID_PASSWORD", "Password hash must not be blank");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return User.builder()
                .id(null)
                .email(validatedEmail)
                .passwordHash(passwordHash)
                .fullName(validatedName)
                .role(role != null ? role : UserRole.STUDENT)
                .institutionId(institutionId)
                .departmentId(departmentId)
                .fotoPerfil(fotoPerfil)
                .birthDate(birthDate)
                .gender(gender)
                .active(true)
                .emailVerified(emailVerified)
                .passwordChangeRequired(passwordChangeRequired)
                .lastLogin(null)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public User updateProfile(String fullName,
                              UUID institutionId,
                              UUID departmentId,
                              String fotoPerfil,
                              LocalDate birthDate,
                              Gender gender) {
        return this.toBuilder()
                .fullName(validateFullName(fullName))
                .institutionId(institutionId)
                .departmentId(departmentId)
                .fotoPerfil(fotoPerfil)
                .birthDate(birthDate)
                .gender(gender)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public User updatePrivileges(UserRole newRole, Boolean newActive) {
        return this.toBuilder()
                .role(newRole != null ? newRole : this.role)
                .active(newActive != null ? newActive : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public User assignOrganization(UUID institutionId, UUID departmentId) {
        return this.toBuilder()
                .institutionId(institutionId)
                .departmentId(departmentId)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public User verifyEmail() {
        return this.toBuilder()
                .emailVerified(true)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public User recordLogin() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return this.toBuilder()
                .lastLogin(now)
                .updatedAt(now)
                .build();
    }

    public User updatePassword(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new BusinessRuleException("INVALID_PASSWORD", "Password hash must not be blank");
        }
        return this.toBuilder()
                .passwordHash(newPasswordHash)
                .passwordChangeRequired(false)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    private static String validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessRuleException("INVALID_FULL_NAME", "Full name must not be blank");
        }
        String trimmed = fullName.trim();
        if (trimmed.length() > 150) {
            throw new BusinessRuleException("INVALID_FULL_NAME", "Full name must not exceed 150 characters");
        }
        return trimmed;
    }
}
