package com.tutordesk.api.controller;

import com.tutordesk.api.dto.BatchDtos.BatchRequest;
import com.tutordesk.api.dto.BatchDtos.BatchResponse;
import com.tutordesk.api.dto.BatchDtos.EnrollStudentsRequest;
import com.tutordesk.api.dto.StudentDtos.StudentResponse;
import com.tutordesk.api.service.BatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<BatchResponse> list(@RequestParam(required = false) Long branchId) {
        return batchService.list(branchId);
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public BatchResponse create(@Valid @RequestBody BatchRequest req) {
        return batchService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public BatchResponse update(@PathVariable Long id, @Valid @RequestBody BatchRequest req) {
        return batchService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        batchService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{batchId}/students")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<StudentResponse> listStudents(@PathVariable Long batchId) {
        return batchService.listEnrolledStudents(batchId);
    }

    @PostMapping("/{batchId}/students")
    @PreAuthorize("hasRole('MANAGER')")
    public List<StudentResponse> enrollStudents(@PathVariable Long batchId, @Valid @RequestBody EnrollStudentsRequest req) {
        return batchService.enrollStudents(batchId, req);
    }

    @DeleteMapping("/{batchId}/students/{studentId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> removeStudent(@PathVariable Long batchId, @PathVariable Long studentId) {
        batchService.removeStudent(batchId, studentId);
        return ResponseEntity.noContent().build();
    }
}
