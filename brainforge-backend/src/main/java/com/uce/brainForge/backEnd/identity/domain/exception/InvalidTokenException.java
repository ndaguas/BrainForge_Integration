package com.uce.brainForge.backEnd.identity.domain.exception;

import com.uce.brainForge.backEnd.common.domain.exception.UnauthorizedException;

public class InvalidTokenException extends UnauthorizedException {
    public InvalidTokenException(String message) {
        super("INVALID_TOKEN", message);
    }

    public InvalidTokenException(String errorCode, String message) {
        super(errorCode, message);
    }
}
