package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequestStatus;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.Gender;
import com.uce.brainForge.backEnd.identity.domain.model.Otp;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.RefreshToken;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.model.UserPreference;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.AccessRequestEntity;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.OtpEntity;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.RefreshTokenEntity;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.UserEntity;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.UserPreferenceEntity;

public final class IdentityPersistenceMapper {

    private IdentityPersistenceMapper() {
    }

    public static User toDomain(UserEntity e) {
        return User.builder()
                .id(e.getId())
                .email(Email.of(e.getEmail()))
                .passwordHash(e.getPasswordHash())
                .fullName(e.getFullName())
                .role(UserRole.fromDbValue(e.getRole()))
                .institutionId(e.getInstitutionId())
                .departmentId(e.getDepartmentId())
                .fotoPerfil(e.getFotoPerfil())
                .birthDate(e.getBirthDate())
                .gender(Gender.fromDbValue(e.getGenero()))
                .active(e.isActive())
                .emailVerified(e.isEmailVerified())
                .passwordChangeRequired(e.isPasswordChangeRequired())
                .lastLogin(e.getLastLogin())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static UserEntity toEntity(User d) {
        UserEntity e = new UserEntity();
        e.setId(d.getId());
        e.setEmail(d.getEmail().value());
        e.setPasswordHash(d.getPasswordHash());
        e.setFullName(d.getFullName());
        e.setRole(d.getRole().toDbValue());
        e.setInstitutionId(d.getInstitutionId());
        e.setDepartmentId(d.getDepartmentId());
        e.setFotoPerfil(d.getFotoPerfil());
        e.setBirthDate(d.getBirthDate());
        e.setGenero(d.getGender() != null ? d.getGender().toDbValue() : null);
        e.setActive(d.isActive());
        e.setEmailVerified(d.isEmailVerified());
        e.setPasswordChangeRequired(d.isPasswordChangeRequired());
        e.setLastLogin(d.getLastLogin());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static UserPreference toDomain(UserPreferenceEntity e) {
        return UserPreference.builder()
                .userId(e.getUserId())
                .preferences(CollectionUtils.mutableMap(e.getPreferences()))
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static UserPreferenceEntity toEntity(UserPreference d) {
        UserPreferenceEntity e = new UserPreferenceEntity();
        e.setUserId(d.getUserId());
        e.setPreferences(CollectionUtils.mutableMap(d.getPreferences()));
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static AccessRequest toDomain(AccessRequestEntity e) {
        return AccessRequest.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .institutionId(e.getInstitutionId())
                .departmentId(e.getDepartmentId())
                .status(AccessRequestStatus.fromDbValue(e.getStatus()))
                .termsAcceptedAt(e.getTermsAcceptedAt())
                .decidedByUserId(e.getDecidedBy())
                .decidedAt(e.getDecidedAt())
                .decisionNote(e.getDecisionNote())
                .createdAt(e.getCreatedAt())
                .build();
    }

    public static AccessRequestEntity toEntity(AccessRequest d) {
        AccessRequestEntity e = new AccessRequestEntity();
        e.setId(d.getId());
        e.setUserId(d.getUserId());
        e.setInstitutionId(d.getInstitutionId());
        e.setDepartmentId(d.getDepartmentId());
        e.setStatus(d.getStatus().toDbValue());
        e.setTermsAcceptedAt(d.getTermsAcceptedAt());
        e.setDecidedBy(d.getDecidedByUserId());
        e.setDecidedAt(d.getDecidedAt());
        e.setDecisionNote(d.getDecisionNote() != null ? d.getDecisionNote() : "");
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }

    public static Otp toDomain(OtpEntity e) {
        return Otp.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .codeHash(e.getCode())
                .purpose(OtpPurpose.fromDbValue(e.getPurpose()))
                .expiresAt(e.getExpiresAt())
                .used(e.isUsed())
                .attempts(e.getAttempts())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static OtpEntity toEntity(Otp d) {
        OtpEntity e = new OtpEntity();
        e.setId(d.getId());
        e.setUserId(d.getUserId());
        e.setCode(d.getCodeHash());
        e.setPurpose(d.getPurpose().toDbValue());
        e.setExpiresAt(d.getExpiresAt());
        e.setUsed(d.isUsed());
        e.setAttempts(d.getAttempts());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static RefreshToken toDomain(RefreshTokenEntity e) {
        return RefreshToken.builder()
                .id(e.getId())
                .jti(e.getJti())
                .familyId(e.getFamilyId())
                .userId(e.getUserId())
                .tokenHash(e.getTokenHash())
                .expiresAt(e.getExpiresAt())
                .revoked(e.isRevoked())
                .revokedAt(e.getRevokedAt())
                .replacedByJti(e.getReplacedByJti())
                .createdAt(e.getCreatedAt())
                .build();
    }

    public static RefreshTokenEntity toEntity(RefreshToken d) {
        RefreshTokenEntity e = new RefreshTokenEntity();
        e.setId(d.getId());
        e.setJti(d.getJti());
        e.setFamilyId(d.getFamilyId());
        e.setUserId(d.getUserId());
        e.setTokenHash(d.getTokenHash());
        e.setExpiresAt(d.getExpiresAt());
        e.setRevoked(d.isRevoked());
        e.setRevokedAt(d.getRevokedAt());
        e.setReplacedByJti(d.getReplacedByJti());
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }
}
