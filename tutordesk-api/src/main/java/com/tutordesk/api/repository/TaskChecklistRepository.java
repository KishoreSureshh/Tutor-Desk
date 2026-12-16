package com.tutordesk.api.repository;

import com.tutordesk.api.entity.TaskChecklist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskChecklistRepository extends JpaRepository<TaskChecklist, Long> {
    List<TaskChecklist> findAllByOrderByIdDesc();
    List<TaskChecklist> findByBranchIdOrderByIdDesc(Long branchId);
}
