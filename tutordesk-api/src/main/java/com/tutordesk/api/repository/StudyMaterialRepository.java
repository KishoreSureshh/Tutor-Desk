package com.tutordesk.api.repository;

import com.tutordesk.api.entity.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {
    List<StudyMaterial> findAllByOrderByCreatedAtDesc();
    List<StudyMaterial> findBySubjectIdOrderByCreatedAtDesc(Long subjectId);
    List<StudyMaterial> findByClassLevelOrderByCreatedAtDesc(Byte classLevel);
}
