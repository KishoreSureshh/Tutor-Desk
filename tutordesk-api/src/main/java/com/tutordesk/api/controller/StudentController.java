package com.tutordesk.api.controller;

import com.tutordesk.api.dto.StudentDtos.StudentRequest;
import com.tutordesk.api.dto.StudentDtos.StudentResponse;
import com.tutordesk.api.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<StudentResponse> list(@RequestParam(required = false) Long branchId) {
        return studentService.list(branchId);
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public StudentResponse create(@Valid @RequestBody StudentRequest req) {
        return studentService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest req) {
        return studentService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        studentService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
