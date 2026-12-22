package com.uce.brainForge.backEnd.identity.domain.exception;

import com.uce.brainForge.backEnd.common.domain.exception.UnauthorizedException;

public class InvalidCredentialsException extends UnauthorizedException {
    public InvalidCredentialsException() {
        super("INVALID_CREDENTIALS", "Invalid email or password");
    }

    public InvalidCredentialsException(String errorCode, String message) {
        super(errorCode, message);
    }
}
