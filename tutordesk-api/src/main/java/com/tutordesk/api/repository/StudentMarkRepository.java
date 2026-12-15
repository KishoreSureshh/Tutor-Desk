package com.tutordesk.api.repository;

import com.tutordesk.api.entity.StudentMark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentMarkRepository extends JpaRepository<StudentMark, Long> {
    Optional<StudentMark> findByBatchTestIdAndStudentId(Long batchTestId, Long studentId);
    List<StudentMark> findByBatchTestIdOrderByIdAsc(Long batchTestId);
}
