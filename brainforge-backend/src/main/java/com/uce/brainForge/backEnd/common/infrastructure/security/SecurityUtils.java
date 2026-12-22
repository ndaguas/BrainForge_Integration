package com.uce.brainForge.backEnd.common.infrastructure.security;

import com.uce.brainForge.backEnd.common.domain.exception.UnauthorizedException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SecurityUtils {

    public AuthenticatedUser requireCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("UNAUTHENTICATED", "No authenticated user present in security context");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof AuthenticatedUser user) {
            return user;
        }
        throw new UnauthorizedException("INVALID_AUTHENTICATION", "Unexpected authentication principal");
    }

    public UUID requireUserId(Authentication authentication) {
        return requireCurrentUser(authentication).userId();
    }

    public UserRole requireUserRole(Authentication authentication) {
        return requireCurrentUser(authentication).role();
    }
}
