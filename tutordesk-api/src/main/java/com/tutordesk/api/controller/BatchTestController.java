package com.tutordesk.api.controller;

import com.tutordesk.api.dto.AssessmentDtos.*;
import com.tutordesk.api.service.BatchTestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batch-tests")
@RequiredArgsConstructor
public class BatchTestController {

    private final BatchTestService batchTestService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<BatchTestResponse> list(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long batchId
    ) {
        return batchTestService.list(branchId, batchId);
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public BatchTestResponse create(@Valid @RequestBody BatchTestRequest req) {
        return batchTestService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public BatchTestResponse update(@PathVariable Long id, @Valid @RequestBody BatchTestRequest req) {
        return batchTestService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        batchTestService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{testId}/marks")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<StudentMarkResponse> getMarks(@PathVariable Long testId) {
        return batchTestService.getMarks(testId);
    }

    @PostMapping("/{testId}/marks")
    @PreAuthorize("hasRole('TEACHER')")
    public List<StudentMarkResponse> saveMarks(@PathVariable Long testId, @Valid @RequestBody SaveMarksRequest req) {
        return batchTestService.saveMarks(testId, req);
    }
}
