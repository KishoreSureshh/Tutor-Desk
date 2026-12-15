package com.tutordesk.api.dto;

import com.tutordesk.api.entity.Student;
import jakarta.validation.constraints.*;

public final class StudentDtos {
    private StudentDtos() {}

    public record StudentRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @NotNull(message = "Class level is required")
            @Min(value = 1, message = "Class level must be between 1 and 12")
            @Max(value = 12, message = "Class level must be between 1 and 12")
            Byte classLevel,
            @NotBlank(message = "Guardian phone is required")
            @Pattern(regexp = "^[0-9+\\-() ]{7,15}$", message = "Guardian phone must be 7-15 characters")
            String guardianPhone
    ) {}

    public record StudentResponse(
            Long id,
            Long branchId,
            String branchName,
            String fullName,
            Byte classLevel,
            String guardianPhone,
            boolean active
    ) {
        public static StudentResponse from(Student s) {
            return new StudentResponse(
                    s.getId(),
                    s.getBranch().getId(),
                    s.getBranch().getName(),
                    s.getFullName(),
                    s.getClassLevel(),
                    s.getGuardianPhone(),
                    s.isActive()
            );
        }
    }
}
