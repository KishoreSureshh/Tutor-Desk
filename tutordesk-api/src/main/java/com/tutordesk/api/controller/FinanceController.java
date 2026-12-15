package com.tutordesk.api.controller;

import com.tutordesk.api.dto.FinanceDtos.*;
import com.tutordesk.api.service.RevenueShareService;
import com.tutordesk.api.service.StudentFeeService;
import com.tutordesk.api.service.TeacherSalaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FinanceController {

    private final StudentFeeService studentFeeService;
    private final TeacherSalaryService teacherSalaryService;
    private final RevenueShareService revenueShareService;

    // --- Student Fees ---
    @GetMapping("/fees")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public List<StudentFeeResponse> listFees(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String billingMonth
    ) {
        return studentFeeService.list(branchId, billingMonth);
    }

    @PostMapping("/fees/generate")
    @PreAuthorize("hasRole('MANAGER')")
    public List<StudentFeeResponse> generateFees(@Valid @RequestBody GenerateFeesRequest req) {
        return studentFeeService.generate(req);
    }

    @PostMapping("/fees/{id}/pay")
    @PreAuthorize("hasRole('MANAGER')")
    public StudentFeeResponse payFee(@PathVariable Long id, @Valid @RequestBody PayFeeRequest req) {
        return studentFeeService.recordPayment(id, req);
    }

    // --- Teacher Salaries ---
    @GetMapping("/salaries")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public List<TeacherSalaryResponse> listSalaries(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String salaryMonth
    ) {
        return teacherSalaryService.list(branchId, salaryMonth);
    }

    @GetMapping("/salaries/my")
    @PreAuthorize("hasRole('TEACHER')")
    public List<TeacherSalaryResponse> listMySalaries() {
        return teacherSalaryService.listMy();
    }

    @PostMapping("/salaries/generate")
    @PreAuthorize("hasRole('MANAGER')")
    public List<TeacherSalaryResponse> generateSalaries(@Valid @RequestBody MonthRequest req) {
        return teacherSalaryService.generate(req.month());
    }

    @PatchMapping("/salaries/{id}/pay")
    @PreAuthorize("hasRole('MANAGER')")
    public TeacherSalaryResponse paySalary(@PathVariable Long id) {
        return teacherSalaryService.markPaid(id);
    }

    // --- Revenue Shares ---
    @GetMapping("/revenue-shares")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public List<RevenueShareResponse> listRevenueShares(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String billingMonth
    ) {
        return revenueShareService.list(branchId, billingMonth);
    }

    @PostMapping("/revenue-shares/generate")
    @PreAuthorize("hasRole('MANAGER')")
    public RevenueShareResponse generateRevenueShare(@Valid @RequestBody MonthRequest req) {
        return revenueShareService.generate(req.month());
    }

    @PatchMapping("/revenue-shares/{id}/submit")
    @PreAuthorize("hasRole('MANAGER')")
    public RevenueShareResponse submitRevenueShare(@PathVariable Long id, @Valid @RequestBody SubmitShareRequest req) {
        return revenueShareService.submit(id, req);
    }

    @PatchMapping("/revenue-shares/{id}/verify")
    @PreAuthorize("hasRole('OWNER')")
    public RevenueShareResponse verifyRevenueShare(@PathVariable Long id) {
        return revenueShareService.verify(id);
    }
}
