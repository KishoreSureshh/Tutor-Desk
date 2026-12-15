package com.tutordesk.api.dto;

import com.tutordesk.api.entity.Batch;
import jakarta.validation.constraints.*;

import java.util.List;

public final class BatchDtos {
    private BatchDtos() {}

    public record BatchRequest(
            @NotBlank(message = "Batch name is required") @Size(max = 100) String name,
            @NotNull(message = "Class level is required")
            @Min(value = 1, message = "Class level must be between 1 and 12")
            @Max(value = 12, message = "Class level must be between 1 and 12")
            Byte classLevel,
            @NotNull(message = "Subject is required") Long subjectId,
            @NotNull(message = "Teacher is required") Long teacherId,
            @NotBlank(message = "Academic year is required") @Size(max = 15) String academicYear
    ) {}

    public record EnrollStudentsRequest(
            @NotEmpty(message = "Select at least one student") List<Long> studentIds
    ) {}

    public record BatchResponse(
            Long id,
            Long branchId,
            String branchName,
            String name,
            Byte classLevel,
            Long subjectId,
            String subjectCode,
            String subjectName,
            Long teacherId,
            String teacherName,
            String academicYear,
            int studentCount,
            boolean active
    ) {
        public static BatchResponse from(Batch b) {
            long activeStudents = b.getStudents().stream().filter(s -> s.isActive()).count();
            return new BatchResponse(
                    b.getId(),
                    b.getBranch().getId(),
                    b.getBranch().getName(),
                    b.getName(),
                    b.getClassLevel(),
                    b.getSubject().getId(),
                    b.getSubject().getCode(),
                    b.getSubject().getName(),
                    b.getTeacher().getId(),
                    b.getTeacher().getUser().getFullName(),
                    b.getAcademicYear(),
                    (int) activeStudents,
                    b.isActive()
            );
        }
    }
}
