package com.uce.brainForge.backEnd.common.domain.exception;

public abstract class DomainException extends RuntimeException {

    private final String errorCode;

    protected DomainException(String errorCode, String message) {
        super(message);
        this.errorCode = (errorCode == null || errorCode.isBlank()) ? "DOMAIN_ERROR" : errorCode;
    }

    protected DomainException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode == null || errorCode.isBlank()) ? "DOMAIN_ERROR" : errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
