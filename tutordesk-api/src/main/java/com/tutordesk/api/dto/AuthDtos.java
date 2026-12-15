package com.tutordesk.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Email or phone is required") String identifier,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record ResetPasswordRequest(
            @NotBlank(message = "New password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String newPassword
    ) {}

    public record UserMeResponse(
            Long id,
            String fullName,
            String email,
            String phone,
            String role,
            boolean mustResetPassword,
            Long branchId,
            String branchName
    ) {}

    public record LoginResponse(
            String token,
            String role,
            boolean mustResetPassword,
            UserMeResponse user
    ) {}
}
