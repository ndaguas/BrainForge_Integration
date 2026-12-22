package com.uce.brainForge.backEnd.common.application.port.out;

public interface PasswordHasher {
    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
