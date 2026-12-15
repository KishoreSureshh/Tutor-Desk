package com.tutordesk.api.repository;

import com.tutordesk.api.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    List<Subject> findAllByOrderByClassLevelAscNameAsc();
}
