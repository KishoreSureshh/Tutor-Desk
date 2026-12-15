package com.tutordesk.api.repository;

import com.tutordesk.api.entity.StudentFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    Optional<StudentFee> findByStudentIdAndBillingMonth(Long studentId, String billingMonth);
    List<StudentFee> findByBranchIdAndBillingMonthOrderByIdDesc(Long branchId, String billingMonth);
    List<StudentFee> findByBranchIdOrderByBillingMonthDescIdDesc(Long branchId);
    List<StudentFee> findAllByOrderByBillingMonthDescIdDesc();
}
