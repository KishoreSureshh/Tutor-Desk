package com.tutordesk.api.repository;

import com.tutordesk.api.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    List<Batch> findByBranchIdAndActiveTrueOrderByIdDesc(Long branchId);
    List<Batch> findByTeacherIdAndActiveTrueOrderByIdDesc(Long teacherId);
    List<Batch> findByActiveTrueOrderByIdDesc();
    Optional<Batch> findByIdAndActiveTrue(Long id);
    boolean existsBySubjectIdAndActiveTrue(Long subjectId);
    long countByBranchIdAndActiveTrue(Long branchId);
    long countByTeacherIdAndActiveTrue(Long teacherId);
}
