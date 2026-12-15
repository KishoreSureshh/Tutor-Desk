package com.tutordesk.api.repository;

import com.tutordesk.api.entity.StudentAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {
    Optional<StudentAttendance> findByStudentIdAndBatchIdAndAttendanceDate(Long studentId, Long batchId, LocalDate attendanceDate);
    List<StudentAttendance> findByBatchIdAndAttendanceDate(Long batchId, LocalDate attendanceDate);
    List<StudentAttendance> findByBatchIdOrderByAttendanceDateDesc(Long batchId);
}
