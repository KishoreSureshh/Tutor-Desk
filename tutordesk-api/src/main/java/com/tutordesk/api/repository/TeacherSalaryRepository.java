package com.tutordesk.api.repository;

import com.tutordesk.api.entity.TeacherSalary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherSalaryRepository extends JpaRepository<TeacherSalary, Long> {
    Optional<TeacherSalary> findByTeacherIdAndSalaryMonth(Long teacherId, String salaryMonth);
    List<TeacherSalary> findByBranchIdAndSalaryMonthOrderByIdDesc(Long branchId, String salaryMonth);
    List<TeacherSalary> findByBranchIdOrderBySalaryMonthDescIdDesc(Long branchId);
    List<TeacherSalary> findByTeacherIdOrderBySalaryMonthDescIdDesc(Long teacherId);
    List<TeacherSalary> findAllByOrderBySalaryMonthDescIdDesc();
}
