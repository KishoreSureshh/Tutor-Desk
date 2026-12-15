package com.tutordesk.api.dto;

import com.tutordesk.api.entity.StudentAttendance;
import com.tutordesk.api.entity.TeacherAttendance;
import com.tutordesk.api.enums.StudentAttendanceStatus;
import com.tutordesk.api.enums.TeacherAttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public final class AttendanceDtos {
    private AttendanceDtos() {}

    public record StudentAttendanceItem(
            @NotNull Long studentId,
            @NotNull StudentAttendanceStatus status
    ) {}

    public record MarkStudentAttendanceRequest(
            @NotNull(message = "Batch is required") Long batchId,
            @NotNull(message = "Attendance date is required") LocalDate attendanceDate,
            @NotEmpty(message = "Attendance items cannot be empty") @Valid List<StudentAttendanceItem> items
    ) {}

    public record StudentAttendanceResponse(
            Long id,
            Long studentId,
            String studentName,
            Long batchId,
            String batchName,
            LocalDate attendanceDate,
            StudentAttendanceStatus status,
            String markedByName
    ) {
        public static StudentAttendanceResponse from(StudentAttendance sa) {
            return new StudentAttendanceResponse(
                    sa.getId(),
                    sa.getStudent().getId(),
                    sa.getStudent().getFullName(),
                    sa.getBatch().getId(),
                    sa.getBatch().getName(),
                    sa.getAttendanceDate(),
                    sa.getStatus(),
                    sa.getMarkedBy().getFullName()
            );
        }
    }

    public record TeacherAttendanceItem(
            @NotNull Long teacherId,
            @NotNull TeacherAttendanceStatus status
    ) {}

    public record MarkTeacherAttendanceRequest(
            @NotNull(message = "Attendance date is required") LocalDate attendanceDate,
            @NotEmpty(message = "Attendance items cannot be empty") @Valid List<TeacherAttendanceItem> items
    ) {}

    public record TeacherAttendanceResponse(
            Long id,
            Long teacherId,
            String teacherName,
            Long branchId,
            String branchName,
            LocalDate attendanceDate,
            TeacherAttendanceStatus status,
            String markedByName
    ) {
        public static TeacherAttendanceResponse from(TeacherAttendance ta) {
            return new TeacherAttendanceResponse(
                    ta.getId(),
                    ta.getTeacher().getId(),
                    ta.getTeacher().getUser().getFullName(),
                    ta.getBranch().getId(),
                    ta.getBranch().getName(),
                    ta.getAttendanceDate(),
                    ta.getStatus(),
                    ta.getMarkedBy().getFullName()
            );
        }
    }
}
