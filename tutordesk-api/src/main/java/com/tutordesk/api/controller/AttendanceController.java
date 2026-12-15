package com.tutordesk.api.controller;

import com.tutordesk.api.dto.AttendanceDtos.*;
import com.tutordesk.api.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<StudentAttendanceResponse> getStudentAttendance(
            @RequestParam Long batchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return attendanceService.getStudentAttendance(batchId, date);
    }

    @PostMapping("/students")
    @PreAuthorize("hasAnyRole('MANAGER', 'TEACHER')")
    public List<StudentAttendanceResponse> markStudentAttendance(@Valid @RequestBody MarkStudentAttendanceRequest req) {
        return attendanceService.markStudentAttendance(req);
    }

    @PutMapping("/students")
    @PreAuthorize("hasAnyRole('MANAGER', 'TEACHER')")
    public List<StudentAttendanceResponse> updateStudentAttendance(@Valid @RequestBody MarkStudentAttendanceRequest req) {
        return attendanceService.markStudentAttendance(req);
    }

    @GetMapping("/teachers")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public List<TeacherAttendanceResponse> getTeacherAttendance(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return attendanceService.getTeacherAttendance(branchId, date);
    }

    @GetMapping("/teachers/my")
    @PreAuthorize("hasRole('TEACHER')")
    public List<TeacherAttendanceResponse> getMyTeacherAttendance() {
        return attendanceService.getMyTeacherAttendance();
    }

    @PostMapping("/teachers")
    @PreAuthorize("hasRole('MANAGER')")
    public List<TeacherAttendanceResponse> markTeacherAttendance(@Valid @RequestBody MarkTeacherAttendanceRequest req) {
        return attendanceService.markTeacherAttendance(req);
    }

    @PutMapping("/teachers")
    @PreAuthorize("hasRole('MANAGER')")
    public List<TeacherAttendanceResponse> updateTeacherAttendance(@Valid @RequestBody MarkTeacherAttendanceRequest req) {
        return attendanceService.markTeacherAttendance(req);
    }
}
