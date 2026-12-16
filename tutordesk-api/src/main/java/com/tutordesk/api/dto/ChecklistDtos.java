package com.tutordesk.api.dto;

import com.tutordesk.api.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ChecklistDtos {
    private ChecklistDtos() {}

    public record CreateChecklistRequest(
            @Size(max = 100) String checklistGroup,
            @NotBlank(message = "Task title is required") @Size(max = 150) String title,
            @Size(max = 500) String description,
            Long branchId,
            @NotNull(message = "Target hierarchy level is required") Role targetRole,
            Long assignedToUserId,
            LocalDate dueDate
    ) {}

    public record CompleteChecklistRequest(
            @Size(max = 300) String completionNote
    ) {}

    public record ChecklistResponse(
            Long id,
            String checklistGroup,
            String title,
            String description,
            Long branchId,
            String branchName,
            String targetRole,
            Long assignedToUserId,
            String assignedToName,
            LocalDate dueDate,
            String status,
            String completionNote,
            String createdByName,
            String completedByName,
            LocalDateTime completedAt,
            String verifiedByName,
            LocalDateTime verifiedAt,
            LocalDateTime createdAt
    ) {}
}
