package com.tutordesk.api.controller;

import com.tutordesk.api.dto.ManagerDtos.CreateManagerRequest;
import com.tutordesk.api.dto.ManagerDtos.ManagerResponse;
import com.tutordesk.api.dto.ManagerDtos.UpdateManagerRequest;
import com.tutordesk.api.service.ManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/managers")
@PreAuthorize("hasRole('OWNER')")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    @GetMapping
    public List<ManagerResponse> getAll() {
        return managerService.getAll();
    }

    @PostMapping
    public ManagerResponse create(@Valid @RequestBody CreateManagerRequest req) {
        return managerService.create(req);
    }

    @PutMapping("/{id}")
    public ManagerResponse update(@PathVariable Long id, @Valid @RequestBody UpdateManagerRequest req) {
        return managerService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        managerService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
