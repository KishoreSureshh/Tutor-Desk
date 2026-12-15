package com.tutordesk.api.repository;

import com.tutordesk.api.entity.MasterTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MasterTestRepository extends JpaRepository<MasterTest, Long> {
    List<MasterTest> findAllByOrderByCreatedAtDesc();
    List<MasterTest> findBySubjectIdOrderByCreatedAtDesc(Long subjectId);
}
