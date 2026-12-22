package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "email is required")
        @Email
        String email,

        @NotBlank(message = "code is required")
        @Pattern(regexp = "\\d{6}", message = "OTP code must be exactly 6 digits")
        String code,

        @NotBlank(message = "newPassword is required")
        @Size(min = 8, max = 128)
        String newPassword
) {
}
