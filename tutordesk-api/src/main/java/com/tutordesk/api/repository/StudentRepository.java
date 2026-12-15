package com.tutordesk.api.repository;

import com.tutordesk.api.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByBranchIdAndActiveTrueOrderByIdDesc(Long branchId);
    List<Student> findByActiveTrueOrderByIdDesc();
    Optional<Student> findByIdAndActiveTrue(Long id);
    long countByBranchIdAndActiveTrue(Long branchId);
    long countByActiveTrue();
}
