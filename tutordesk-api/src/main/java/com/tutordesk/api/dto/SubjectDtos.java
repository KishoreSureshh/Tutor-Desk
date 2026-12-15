package com.tutordesk.api.dto;

import com.tutordesk.api.entity.Subject;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class SubjectDtos {
    private SubjectDtos() {}

    public record SubjectRequest(
            @NotBlank(message = "Subject code is required") @Size(max = 10) String code,
            @NotBlank(message = "Subject name is required") @Size(max = 80) String name,
            @NotNull(message = "Class level is required")
            @Min(value = 1, message = "Class level must be between 1 and 12")
            @Max(value = 12, message = "Class level must be between 1 and 12")
            Byte classLevel
    ) {}

    public record SubjectResponse(
            Long id,
            String code,
            String name,
            Byte classLevel
    ) {
        public static SubjectResponse from(Subject s) {
            return new SubjectResponse(s.getId(), s.getCode(), s.getName(), s.getClassLevel());
        }
    }
}
