package com.uce.brainForge.backEnd.common.domain.exception;

public class UnauthorizedException extends DomainException {

    public UnauthorizedException(String errorCode, String message) {
        super(errorCode, message);
    }

    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message);
    }
}
