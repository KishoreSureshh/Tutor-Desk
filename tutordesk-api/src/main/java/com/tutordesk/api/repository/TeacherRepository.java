package com.tutordesk.api.repository;

import com.tutordesk.api.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUserId(Long userId);
    List<Teacher> findByBranchIdAndUserActiveTrueOrderByIdDesc(Long branchId);
    List<Teacher> findByBranchIdOrderByIdDesc(Long branchId);
    List<Teacher> findAllByOrderByIdDesc();
    long countByBranchIdAndUserActiveTrue(Long branchId);
}
