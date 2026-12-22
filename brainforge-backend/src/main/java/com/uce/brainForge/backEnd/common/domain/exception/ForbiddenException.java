package com.uce.brainForge.backEnd.common.domain.exception;

public class ForbiddenException extends DomainException {

    public ForbiddenException(String errorCode, String message) {
        super(errorCode, message);
    }

    public ForbiddenException(String message) {
        super("FORBIDDEN", message);
    }
}
