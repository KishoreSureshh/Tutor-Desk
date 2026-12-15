package com.tutordesk.api.repository;

import com.tutordesk.api.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByActiveTrue();
    Optional<Branch> findByIdAndActiveTrue(Long id);
    Optional<Branch> findByManagerIdAndActiveTrue(Long managerId);
    Optional<Branch> findByManagerId(Long managerId);
}
