package com.uce.brainForge.backEnd.common.shared;

import java.util.UUID;

public record AuthenticatedUser(
        UUID userId,
        String email,
        UserRole role
) {
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isProfessor() {
        return role == UserRole.PROFESSOR;
    }

    public boolean isStudent() {
        return role == UserRole.STUDENT;
    }
}
