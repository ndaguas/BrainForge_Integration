package com.uce.brainForge.backEnd.identity.domain.exception;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

public class InvalidEmailException extends BusinessRuleException {
    public InvalidEmailException(String message) {
        super("INVALID_EMAIL", message);
    }
}
