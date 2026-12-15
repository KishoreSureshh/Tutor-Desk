package com.tutordesk.api.dto;

import com.tutordesk.api.entity.BatchTest;
import com.tutordesk.api.entity.StudentMark;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class AssessmentDtos {
    private AssessmentDtos() {}

    public record BatchTestRequest(
            @NotNull(message = "Batch is required") Long batchId,
            Long masterTestId,
            @Size(max = 150) String title,
            @NotNull(message = "Test date is required") LocalDate testDate,
            @Min(value = 1, message = "Total marks must be at least 1") Integer totalMarks
    ) {}

    public record BatchTestResponse(
            Long id,
            Long batchId,
            String batchName,
            String subjectName,
            Long masterTestId,
            Long teacherId,
            String teacherName,
            String title,
            LocalDate testDate,
            Integer totalMarks
    ) {
        public static BatchTestResponse from(BatchTest bt) {
            return new BatchTestResponse(
                    bt.getId(),
                    bt.getBatch().getId(),
                    bt.getBatch().getName(),
                    bt.getBatch().getSubject().getName(),
                    bt.getMasterTest() != null ? bt.getMasterTest().getId() : null,
                    bt.getTeacher().getId(),
                    bt.getTeacher().getUser().getFullName(),
                    bt.getTitle(),
                    bt.getTestDate(),
                    bt.getTotalMarks()
            );
        }
    }

    public record StudentMarkItem(
            @NotNull Long studentId,
            @NotNull @DecimalMin("0.00") BigDecimal marksObtained,
            Boolean passed,
            @Size(max = 255) String remarks
    ) {}

    public record SaveMarksRequest(
            @NotEmpty(message = "At least one student mark is required") @Valid List<StudentMarkItem> items
    ) {}

    public record StudentMarkResponse(
            Long id,
            Long batchTestId,
            Long studentId,
            String studentName,
            BigDecimal marksObtained,
            Integer totalMarks,
            boolean passed,
            String remarks
    ) {
        public static StudentMarkResponse from(StudentMark sm) {
            return new StudentMarkResponse(
                    sm.getId(),
                    sm.getBatchTest().getId(),
                    sm.getStudent().getId(),
                    sm.getStudent().getFullName(),
                    sm.getMarksObtained(),
                    sm.getBatchTest().getTotalMarks(),
                    sm.isPassed(),
                    sm.getRemarks()
            );
        }
    }
}
