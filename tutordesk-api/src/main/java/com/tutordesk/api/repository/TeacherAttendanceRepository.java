package com.tutordesk.api.repository;

import com.tutordesk.api.entity.TeacherAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TeacherAttendanceRepository extends JpaRepository<TeacherAttendance, Long> {
    Optional<TeacherAttendance> findByTeacherIdAndAttendanceDate(Long teacherId, LocalDate attendanceDate);
    List<TeacherAttendance> findByBranchIdAndAttendanceDate(Long branchId, LocalDate attendanceDate);
    List<TeacherAttendance> findByTeacherIdAndAttendanceDateBetweenOrderByAttendanceDateDesc(Long teacherId, LocalDate start, LocalDate end);
    List<TeacherAttendance> findByTeacherIdOrderByAttendanceDateDesc(Long teacherId);
    List<TeacherAttendance> findByBranchIdOrderByAttendanceDateDesc(Long branchId);
}
