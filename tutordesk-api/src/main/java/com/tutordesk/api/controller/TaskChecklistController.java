package com.tutordesk.api.controller;

import com.tutordesk.api.dto.ChecklistDtos.ChecklistResponse;
import com.tutordesk.api.dto.ChecklistDtos.CompleteChecklistRequest;
import com.tutordesk.api.dto.ChecklistDtos.CreateChecklistRequest;
import com.tutordesk.api.enums.ChecklistStatus;
import com.tutordesk.api.service.TaskChecklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checklists")
@RequiredArgsConstructor
public class TaskChecklistController {

    private final TaskChecklistService checklistService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<ChecklistResponse> list(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) ChecklistStatus status
    ) {
        return checklistService.list(branchId, status);
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public List<ChecklistResponse> create(@Valid @RequestBody CreateChecklistRequest req) {
        return checklistService.create(req);
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('MANAGER', 'TEACHER')")
    public ChecklistResponse complete(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid CompleteChecklistRequest req
    ) {
        return checklistService.complete(id, req);
    }

    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ChecklistResponse verify(@PathVariable Long id) {
        return checklistService.verify(id);
    }

    @PatchMapping("/{id}/reopen")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ChecklistResponse reopen(@PathVariable Long id) {
        return checklistService.reopen(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        checklistService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
