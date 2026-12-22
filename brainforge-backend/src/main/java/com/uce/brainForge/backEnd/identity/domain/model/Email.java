package com.uce.brainForge.backEnd.identity.domain.model;

import com.uce.brainForge.backEnd.identity.domain.exception.InvalidEmailException;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Email {
        if (value == null || value.isBlank()) {
            throw new InvalidEmailException("Email must not be blank");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 255) {
            throw new InvalidEmailException("Email must not exceed 255 characters");
        }
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new InvalidEmailException("Invalid email format: " + value);
        }
        value = normalized;
    }

    public static Email of(String rawEmail) {
        return new Email(rawEmail);
    }
}
