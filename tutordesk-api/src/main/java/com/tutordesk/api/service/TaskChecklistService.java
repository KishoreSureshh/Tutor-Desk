package com.tutordesk.api.service;

import com.tutordesk.api.dto.ChecklistDtos.ChecklistResponse;
import com.tutordesk.api.dto.ChecklistDtos.CompleteChecklistRequest;
import com.tutordesk.api.dto.ChecklistDtos.CreateChecklistRequest;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.TaskChecklist;
import com.tutordesk.api.entity.Teacher;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.ChecklistStatus;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BranchRepository;
import com.tutordesk.api.repository.TaskChecklistRepository;
import com.tutordesk.api.repository.TeacherRepository;
import com.tutordesk.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages hierarchical task checklists:
 * Level 1 (OWNER) creates tasks -> Level 2/3 completes -> one level up verifies.
 */
@Service
@RequiredArgsConstructor
public class TaskChecklistService {

    private final TaskChecklistRepository checklistRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<ChecklistResponse> list(Long branchId, ChecklistStatus status) {
        User user = currentUserService.requireUser();
        List<TaskChecklist> items;

        if (user.getRole() == Role.OWNER) {
            items = branchId != null
                    ? checklistRepository.findByBranchIdOrderByIdDesc(branchId)
                    : checklistRepository.findAllByOrderByIdDesc();
        } else if (user.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            items = checklistRepository.findByBranchIdOrderByIdDesc(branch.getId());
        } else if (user.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            items = checklistRepository.findByBranchIdOrderByIdDesc(teacher.getBranch().getId()).stream()
                    .filter(t -> t.getTargetRole() == Role.TEACHER)
                    .filter(t -> t.getAssignedTo() == null || t.getAssignedTo().getId().equals(user.getId()))
                    .toList();
        } else {
            throw ApiException.forbidden("Checklist access not permitted");
        }

        if (status != null) {
            items = items.stream().filter(t -> t.getStatus() == status).toList();
        }
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional
    public List<ChecklistResponse> create(CreateChecklistRequest req) {
        User owner = currentUserService.requireUser();
        if (req.targetRole() != Role.MANAGER && req.targetRole() != Role.TEACHER) {
            throw ApiException.badRequest("Target hierarchy level must be MANAGER (Level 2) or TEACHER (Level 3)");
        }

        String group = (req.checklistGroup() == null || req.checklistGroup().isBlank())
                ? "General"
                : req.checklistGroup().trim();

        List<Branch> targetBranches;
        if (req.branchId() != null) {
            Branch branch = branchRepository.findByIdAndActiveTrue(req.branchId())
                    .orElseThrow(() -> ApiException.notFound("Active unit/branch not found"));
            targetBranches = List.of(branch);
        } else {
            if (req.assignedToUserId() != null) {
                throw ApiException.badRequest("Select a specific unit/branch when assigning to a specific person");
            }
            targetBranches = branchRepository.findByActiveTrue();
            if (targetBranches.isEmpty()) {
                throw ApiException.badRequest("Create at least one active unit/branch before adding checklist tasks");
            }
        }

        User assignee = null;
        if (req.assignedToUserId() != null) {
            assignee = resolveAssignee(req.assignedToUserId(), targetBranches.get(0), req.targetRole());
        }

        List<TaskChecklist> saved = new ArrayList<>();
        for (Branch branch : targetBranches) {
            TaskChecklist item = TaskChecklist.builder()
                    .checklistGroup(group)
                    .title(req.title().trim())
                    .description(req.description() != null ? req.description().trim() : null)
                    .branch(branch)
                    .targetRole(req.targetRole())
                    .assignedTo(assignee)
                    .dueDate(req.dueDate())
                    .status(ChecklistStatus.PENDING)
                    .createdBy(owner)
                    .build();
            saved.add(checklistRepository.save(item));
        }

        return saved.stream().map(this::toResponse).toList();
    }

    @Transactional
    public ChecklistResponse complete(Long id, CompleteChecklistRequest req) {
        User user = currentUserService.requireUser();
        TaskChecklist item = checklistRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Checklist task not found"));

        if (item.getStatus() != ChecklistStatus.PENDING) {
            throw ApiException.conflict("Only PENDING tasks can be marked completed");
        }

        Branch userBranch = currentUserService.resolveBranch(user)
                .orElseThrow(() -> ApiException.forbidden("Only Level 2 or Level 3 hierarchy users can complete tasks"));
        if (!item.getBranch().getId().equals(userBranch.getId())) {
            throw ApiException.forbidden("Task belongs to another unit/branch");
        }
        if (item.getTargetRole() != user.getRole()) {
            throw ApiException.forbidden("This task is assigned to another hierarchy level");
        }
        if (item.getAssignedTo() != null && !item.getAssignedTo().getId().equals(user.getId())) {
            throw ApiException.forbidden("This task is assigned to a different user");
        }

        item.setStatus(ChecklistStatus.COMPLETED);
        item.setCompletionNote(req != null && req.completionNote() != null ? req.completionNote().trim() : null);
        item.setCompletedBy(user);
        item.setCompletedAt(LocalDateTime.now());
        return toResponse(checklistRepository.save(item));
    }

    @Transactional
    public ChecklistResponse verify(Long id) {
        User user = currentUserService.requireUser();
        TaskChecklist item = findAndAuthorizeSupervisor(id, user);

        if (item.getStatus() != ChecklistStatus.COMPLETED) {
            throw ApiException.conflict("Task must be COMPLETED before verification");
        }

        item.setStatus(ChecklistStatus.VERIFIED);
        item.setVerifiedBy(user);
        item.setVerifiedAt(LocalDateTime.now());
        return toResponse(checklistRepository.save(item));
    }

    @Transactional
    public ChecklistResponse reopen(Long id) {
        User user = currentUserService.requireUser();
        TaskChecklist item = findAndAuthorizeSupervisor(id, user);

        if (item.getStatus() != ChecklistStatus.COMPLETED) {
            throw ApiException.conflict("Only COMPLETED tasks awaiting verification can be reopened");
        }

        item.setStatus(ChecklistStatus.PENDING);
        item.setCompletedBy(null);
        item.setCompletedAt(null);
        item.setVerifiedBy(null);
        item.setVerifiedAt(null);
        return toResponse(checklistRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        TaskChecklist item = checklistRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Checklist task not found"));
        checklistRepository.delete(item);
    }

    private TaskChecklist findAndAuthorizeSupervisor(Long id, User user) {
        TaskChecklist item = checklistRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Checklist task not found"));

        if (user.getRole() == Role.OWNER) {
            return item;
        }
        if (user.getRole() == Role.MANAGER) {
            Branch managerBranch = currentUserService.requireManagerBranch();
            if (!item.getBranch().getId().equals(managerBranch.getId())) {
                throw ApiException.forbidden("Task belongs to another unit/branch");
            }
            if (item.getTargetRole() != Role.TEACHER) {
                throw ApiException.forbidden("Level 2 can only verify Level 3 tasks; Level 1 verifies Level 2 tasks");
            }
            return item;
        }
        throw ApiException.forbidden("Only higher hierarchy levels can verify tasks");
    }

    private User resolveAssignee(Long userId, Branch branch, Role targetRole) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Assigned user not found"));
        if (!target.isActive() || target.getRole() != targetRole) {
            throw ApiException.badRequest("Assigned user must be active and match the selected hierarchy level");
        }
        if (targetRole == Role.MANAGER) {
            if (branch.getManager() == null || !branch.getManager().getId().equals(target.getId())) {
                throw ApiException.badRequest("Selected Level 2 user does not manage this unit/branch");
            }
        } else {
            Teacher teacher = teacherRepository.findByUserId(target.getId())
                    .orElseThrow(() -> ApiException.badRequest("Selected Level 3 user profile not found"));
            if (!teacher.getBranch().getId().equals(branch.getId())) {
                throw ApiException.badRequest("Selected Level 3 user belongs to a different unit/branch");
            }
        }
        return target;
    }

    private ChecklistResponse toResponse(TaskChecklist t) {
        return new ChecklistResponse(
                t.getId(),
                t.getChecklistGroup(),
                t.getTitle(),
                t.getDescription(),
                t.getBranch().getId(),
                t.getBranch().getName(),
                t.getTargetRole().name(),
                t.getAssignedTo() != null ? t.getAssignedTo().getId() : null,
                t.getAssignedTo() != null ? t.getAssignedTo().getFullName() : null,
                t.getDueDate(),
                t.getStatus().name(),
                t.getCompletionNote(),
                t.getCreatedBy().getFullName(),
                t.getCompletedBy() != null ? t.getCompletedBy().getFullName() : null,
                t.getCompletedAt(),
                t.getVerifiedBy() != null ? t.getVerifiedBy().getFullName() : null,
                t.getVerifiedAt(),
                t.getCreatedAt()
        );
    }
}
