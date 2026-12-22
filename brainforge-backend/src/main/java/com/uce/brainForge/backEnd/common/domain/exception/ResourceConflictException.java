package com.uce.brainForge.backEnd.common.domain.exception;

public class ResourceConflictException extends DomainException {

    public ResourceConflictException(String errorCode, String message) {
        super(errorCode, message);
    }

    public ResourceConflictException(String message) {
        super("RESOURCE_CONFLICT", message);
    }
}
