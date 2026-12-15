package com.tutordesk.api.dto;

import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class ManagerDtos {
    private ManagerDtos() {}

    public record CreateManagerRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @Email(message = "Invalid email format") @Size(max = 150) String email,
            @NotBlank(message = "Phone is required")
            @Pattern(regexp = "^[0-9+\\-() ]{7,15}$", message = "Phone must be 7-15 characters")
            String phone,
            @NotBlank(message = "Temporary password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String tempPassword,
            Long branchId
    ) {}

    public record UpdateManagerRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @Email(message = "Invalid email format") @Size(max = 150) String email,
            @NotBlank(message = "Phone is required")
            @Pattern(regexp = "^[0-9+\\-() ]{7,15}$", message = "Phone must be 7-15 characters")
            String phone,
            Long branchId,
            Boolean active
    ) {}

    public record ManagerResponse(
            Long id,
            String fullName,
            String email,
            String phone,
            boolean mustResetPassword,
            boolean active,
            Long branchId,
            String branchName
    ) {
        public static ManagerResponse from(User u, Branch branch) {
            return new ManagerResponse(
                    u.getId(),
                    u.getFullName(),
                    u.getEmail(),
                    u.getPhone(),
                    u.isMustResetPassword(),
                    u.isActive(),
                    branch != null ? branch.getId() : null,
                    branch != null ? branch.getName() : null
            );
        }
    }
}
