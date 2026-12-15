package com.tutordesk.api.controller;

import com.tutordesk.api.dto.TeacherDtos.CreateTeacherRequest;
import com.tutordesk.api.dto.TeacherDtos.TeacherResponse;
import com.tutordesk.api.dto.TeacherDtos.UpdateTeacherRequest;
import com.tutordesk.api.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public List<TeacherResponse> list(@RequestParam(required = false) Long branchId) {
        return teacherService.list(branchId);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('TEACHER')")
    public TeacherResponse me() {
        return teacherService.getOwnProfile();
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public TeacherResponse create(@Valid @RequestBody CreateTeacherRequest req) {
        return teacherService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public TeacherResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTeacherRequest req) {
        return teacherService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        teacherService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
