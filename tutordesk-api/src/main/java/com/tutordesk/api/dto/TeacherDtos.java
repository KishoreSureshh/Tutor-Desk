package com.tutordesk.api.dto;

import com.tutordesk.api.dto.SubjectDtos.SubjectResponse;
import com.tutordesk.api.entity.Teacher;
import com.tutordesk.api.enums.SalaryType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public final class TeacherDtos {
    private TeacherDtos() {}

    public record CreateTeacherRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @Email(message = "Invalid email format") @Size(max = 150) String email,
            @NotBlank(message = "Phone is required")
            @Pattern(regexp = "^[0-9+\\-() ]{7,15}$", message = "Phone must be 7-15 characters")
            String phone,
            @NotBlank(message = "Temporary password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String tempPassword,
            SalaryType salaryType,
            @DecimalMin(value = "0.00", message = "Base salary cannot be negative")
            BigDecimal baseSalary,
            LocalDate joinedDate,
            List<Long> subjectIds
    ) {}

    public record UpdateTeacherRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @Email(message = "Invalid email format") @Size(max = 150) String email,
            @NotBlank(message = "Phone is required")
            @Pattern(regexp = "^[0-9+\\-() ]{7,15}$", message = "Phone must be 7-15 characters")
            String phone,
            SalaryType salaryType,
            @DecimalMin(value = "0.00", message = "Base salary cannot be negative")
            BigDecimal baseSalary,
            LocalDate joinedDate,
            List<Long> subjectIds,
            Boolean active
    ) {}

    public record TeacherResponse(
            Long id,
            Long userId,
            String fullName,
            String email,
            String phone,
            Long branchId,
            String branchName,
            SalaryType salaryType,
            BigDecimal baseSalary,
            LocalDate joinedDate,
            boolean active,
            boolean mustResetPassword,
            List<SubjectResponse> subjects
    ) {
        public static TeacherResponse from(Teacher t) {
            List<SubjectResponse> subjectList = t.getSubjects().stream()
                    .sorted(Comparator.comparing(s -> s.getName()))
                    .map(SubjectResponse::from)
                    .toList();
            return new TeacherResponse(
                    t.getId(),
                    t.getUser().getId(),
                    t.getUser().getFullName(),
                    t.getUser().getEmail(),
                    t.getUser().getPhone(),
                    t.getBranch().getId(),
                    t.getBranch().getName(),
                    t.getSalaryType(),
                    t.getBaseSalary(),
                    t.getJoinedDate(),
                    t.getUser().isActive(),
                    t.getUser().isMustResetPassword(),
                    subjectList
            );
        }
    }
}
