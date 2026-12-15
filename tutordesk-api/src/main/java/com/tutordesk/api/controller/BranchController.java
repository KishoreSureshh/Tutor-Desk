package com.tutordesk.api.controller;

import com.tutordesk.api.dto.BranchDtos.BranchRequest;
import com.tutordesk.api.dto.BranchDtos.BranchResponse;
import com.tutordesk.api.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public List<BranchResponse> getAll() {
        return branchService.getAllActive();
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('MANAGER', 'TEACHER')")
    public BranchResponse getMyBranch() {
        return branchService.getMyBranch();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public BranchResponse getById(@PathVariable Long id) {
        return branchService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public BranchResponse create(@Valid @RequestBody BranchRequest req) {
        return branchService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public BranchResponse update(@PathVariable Long id, @Valid @RequestBody BranchRequest req) {
        return branchService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        branchService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
