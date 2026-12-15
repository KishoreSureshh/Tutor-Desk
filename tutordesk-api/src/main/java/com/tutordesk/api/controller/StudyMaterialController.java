package com.tutordesk.api.controller;

import com.tutordesk.api.dto.ContentDtos.StudyMaterialResponse;
import com.tutordesk.api.service.StudyMaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class StudyMaterialController {

    private final StudyMaterialService studyMaterialService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<StudyMaterialResponse> list(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Byte classLevel
    ) {
        return studyMaterialService.list(subjectId, classLevel);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('OWNER')")
    public StudyMaterialResponse upload(
            @RequestParam Long subjectId,
            @RequestParam Byte classLevel,
            @RequestParam String title,
            @RequestParam MultipartFile file
    ) {
        return studyMaterialService.upload(subjectId, classLevel, title, file);
    }

    @GetMapping("/{id}/download-url")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public Map<String, String> downloadUrl(@PathVariable Long id) {
        return Map.of("url", studyMaterialService.getDownloadUrl(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studyMaterialService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
