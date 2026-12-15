package com.tutordesk.api.controller;

import com.tutordesk.api.dto.SubjectDtos.SubjectRequest;
import com.tutordesk.api.dto.SubjectDtos.SubjectResponse;
import com.tutordesk.api.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<SubjectResponse> getAll() {
        return subjectService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public SubjectResponse create(@Valid @RequestBody SubjectRequest req) {
        return subjectService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public SubjectResponse update(@PathVariable Long id, @Valid @RequestBody SubjectRequest req) {
        return subjectService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        subjectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
