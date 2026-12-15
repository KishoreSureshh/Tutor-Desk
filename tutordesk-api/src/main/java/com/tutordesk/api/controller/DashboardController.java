package com.tutordesk.api.controller;

import com.tutordesk.api.dto.DashboardDtos.ManagerDashboardResponse;
import com.tutordesk.api.dto.DashboardDtos.OwnerDashboardResponse;
import com.tutordesk.api.dto.DashboardDtos.TeacherDashboardResponse;
import com.tutordesk.api.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/owner")
    @PreAuthorize("hasRole('OWNER')")
    public OwnerDashboardResponse owner() {
        return dashboardService.ownerDashboard();
    }

    @GetMapping("/manager")
    @PreAuthorize("hasRole('MANAGER')")
    public ManagerDashboardResponse manager() {
        return dashboardService.managerDashboard();
    }

    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER')")
    public TeacherDashboardResponse teacher() {
        return dashboardService.teacherDashboard();
    }
}
