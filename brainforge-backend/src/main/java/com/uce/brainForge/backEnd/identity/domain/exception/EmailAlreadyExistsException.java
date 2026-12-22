package com.uce.brainForge.backEnd.identity.domain.exception;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;

public class EmailAlreadyExistsException extends ResourceConflictException {
    public EmailAlreadyExistsException(String email) {
        super("EMAIL_ALREADY_EXISTS", "An account with email already exists: " + email);
    }
}
