package com.tutordesk.api.controller;

import com.tutordesk.api.dto.ContentDtos.MasterTestResponse;
import com.tutordesk.api.service.MasterTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/master-tests")
@RequiredArgsConstructor
public class MasterTestController {

    private final MasterTestService masterTestService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<MasterTestResponse> list(@RequestParam(required = false) Long subjectId) {
        return masterTestService.list(subjectId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('OWNER')")
    public MasterTestResponse create(
            @RequestParam Long subjectId,
            @RequestParam Byte classLevel,
            @RequestParam String title,
            @RequestParam Integer totalMarks,
            @RequestParam(required = false) MultipartFile file
    ) {
        return masterTestService.create(subjectId, classLevel, title, totalMarks, file);
    }

    @GetMapping("/{id}/download-url")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public Map<String, String> downloadUrl(@PathVariable Long id) {
        return Map.of("url", masterTestService.getDownloadUrl(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        masterTestService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
