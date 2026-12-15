package com.tutordesk.api.dto;

import com.tutordesk.api.entity.RevenueShare;
import com.tutordesk.api.entity.StudentFee;
import com.tutordesk.api.entity.TeacherSalary;
import com.tutordesk.api.enums.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class FinanceDtos {
    private FinanceDtos() {}

    public static final String MONTH_REGEX = "^\\d{4}-(0[1-9]|1[0-2])$";

    // --- Student Fees ---
    public record GenerateFeesRequest(
            @NotBlank @Pattern(regexp = MONTH_REGEX, message = "Billing month must be YYYY-MM") String billingMonth,
            @NotNull @DecimalMin("0.01") BigDecimal amountDue,
            @NotNull LocalDate dueDate,
            Long studentId
    ) {}

    public record PayFeeRequest(
            @NotNull @DecimalMin(value = "0.01", message = "Payment amount must be positive") BigDecimal amount
    ) {}

    public record StudentFeeResponse(
            Long id,
            Long studentId,
            String studentName,
            Byte classLevel,
            Long branchId,
            String branchName,
            String billingMonth,
            BigDecimal amountDue,
            BigDecimal amountPaid,
            FeeStatus status,
            LocalDate dueDate,
            LocalDateTime paidAt
    ) {
        public static StudentFeeResponse from(StudentFee f) {
            return new StudentFeeResponse(
                    f.getId(),
                    f.getStudent().getId(),
                    f.getStudent().getFullName(),
                    f.getStudent().getClassLevel(),
                    f.getBranch().getId(),
                    f.getBranch().getName(),
                    f.getBillingMonth(),
                    f.getAmountDue(),
                    f.getAmountPaid(),
                    f.getStatus(),
                    f.getDueDate(),
                    f.getPaidAt()
            );
        }
    }

    // --- Teacher Salaries ---
    public record MonthRequest(
            @NotBlank @Pattern(regexp = MONTH_REGEX, message = "Month must be YYYY-MM") String month
    ) {}

    public record TeacherSalaryResponse(
            Long id,
            Long teacherId,
            String teacherName,
            SalaryType salaryType,
            BigDecimal baseSalary,
            Long branchId,
            String branchName,
            String salaryMonth,
            Integer daysPresent,
            BigDecimal netAmount,
            SalaryStatus status,
            LocalDateTime paidAt
    ) {
        public static TeacherSalaryResponse from(TeacherSalary s) {
            return new TeacherSalaryResponse(
                    s.getId(),
                    s.getTeacher().getId(),
                    s.getTeacher().getUser().getFullName(),
                    s.getTeacher().getSalaryType(),
                    s.getTeacher().getBaseSalary(),
                    s.getBranch().getId(),
                    s.getBranch().getName(),
                    s.getSalaryMonth(),
                    s.getDaysPresent(),
                    s.getNetAmount(),
                    s.getStatus(),
                    s.getPaidAt()
            );
        }
    }

    // --- Revenue Shares ---
    public record SubmitShareRequest(
            @NotNull @DecimalMin("0.00") BigDecimal paidAmount,
            @NotBlank(message = "Payment reference is required") @Size(max = 100) String paymentRef
    ) {}

    public record RevenueShareResponse(
            Long id,
            Long branchId,
            String branchName,
            ShareType shareType,
            BigDecimal shareValue,
            String billingMonth,
            BigDecimal expectedAmount,
            BigDecimal paidAmount,
            ShareStatus status,
            String paymentRef,
            LocalDateTime paidAt,
            String verifiedByName
    ) {
        public static RevenueShareResponse from(RevenueShare rs) {
            return new RevenueShareResponse(
                    rs.getId(),
                    rs.getBranch().getId(),
                    rs.getBranch().getName(),
                    rs.getBranch().getShareType(),
                    rs.getBranch().getShareValue(),
                    rs.getBillingMonth(),
                    rs.getExpectedAmount(),
                    rs.getPaidAmount(),
                    rs.getStatus(),
                    rs.getPaymentRef(),
                    rs.getPaidAt(),
                    rs.getVerifiedBy() != null ? rs.getVerifiedBy().getFullName() : null
            );
        }
    }
}
