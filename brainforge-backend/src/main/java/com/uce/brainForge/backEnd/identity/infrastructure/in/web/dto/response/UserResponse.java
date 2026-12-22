package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.domain.model.User;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        UserRole role,
        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,
        LocalDate birthDate,
        String gender,
        boolean active,
        boolean emailVerified,
        boolean passwordChangeRequired,
        OffsetDateTime lastLogin,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static UserResponse fromDomain(User u) {
        return new UserResponse(
                u.getId(), u.getEmail().value(), u.getFullName(), u.getRole(),
                u.getInstitutionId(), u.getDepartmentId(), u.getFotoPerfil(), u.getBirthDate(),
                u.getGender() != null ? u.getGender().toDbValue() : null,
                u.isActive(), u.isEmailVerified(), u.isPasswordChangeRequired(),
                u.getLastLogin(), u.getCreatedAt(), u.getUpdatedAt()
        );
    }

    public static UserResponse fromView(UserView v) {
        return new UserResponse(
                v.id(), v.email(), v.fullName(), v.role(),
                v.institutionId(), v.departmentId(), v.fotoPerfil(), v.birthDate(),
                v.gender(), v.active(), v.emailVerified(), v.passwordChangeRequired(),
                v.lastLogin(), v.createdAt(), v.updatedAt()
        );
    }
}
