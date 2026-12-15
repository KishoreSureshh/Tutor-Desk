package com.tutordesk.api.controller;

import com.tutordesk.api.dto.TimetableDtos.TimetableRequest;
import com.tutordesk.api.dto.TimetableDtos.TimetableResponse;
import com.tutordesk.api.service.TimetableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetables")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'TEACHER')")
    public List<TimetableResponse> list(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long batchId
    ) {
        return timetableService.list(branchId, batchId);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('TEACHER')")
    public List<TimetableResponse> listMy() {
        return timetableService.listMy();
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public TimetableResponse create(@Valid @RequestBody TimetableRequest req) {
        return timetableService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public TimetableResponse update(@PathVariable Long id, @Valid @RequestBody TimetableRequest req) {
        return timetableService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        timetableService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
