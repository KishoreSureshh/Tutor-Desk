package com.tutordesk.api.repository;

import com.tutordesk.api.entity.BatchTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BatchTestRepository extends JpaRepository<BatchTest, Long> {
    List<BatchTest> findByBatchIdOrderByTestDateDesc(Long batchId);
    List<BatchTest> findByTeacherIdOrderByTestDateDesc(Long teacherId);
    List<BatchTest> findByBatchBranchIdOrderByTestDateDesc(Long branchId);
    List<BatchTest> findAllByOrderByTestDateDesc();
}
