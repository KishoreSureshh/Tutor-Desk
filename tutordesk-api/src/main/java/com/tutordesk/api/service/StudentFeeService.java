package com.tutordesk.api.service;

import com.tutordesk.api.dto.FinanceDtos.GenerateFeesRequest;
import com.tutordesk.api.dto.FinanceDtos.PayFeeRequest;
import com.tutordesk.api.dto.FinanceDtos.StudentFeeResponse;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.Student;
import com.tutordesk.api.entity.StudentFee;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.FeeStatus;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.StudentFeeRepository;
import com.tutordesk.api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentFeeService {

    private final StudentFeeRepository studentFeeRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<StudentFeeResponse> list(Long branchIdFilter, String billingMonth) {
        User current = currentUserService.requireUser();
        List<StudentFee> fees;
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            fees = (billingMonth != null && !billingMonth.isBlank())
                    ? studentFeeRepository.findByBranchIdAndBillingMonthOrderByIdDesc(branch.getId(), billingMonth.trim())
                    : studentFeeRepository.findByBranchIdOrderByBillingMonthDescIdDesc(branch.getId());
        } else {
            if (branchIdFilter != null && billingMonth != null && !billingMonth.isBlank()) {
                fees = studentFeeRepository.findByBranchIdAndBillingMonthOrderByIdDesc(branchIdFilter, billingMonth.trim());
            } else if (branchIdFilter != null) {
                fees = studentFeeRepository.findByBranchIdOrderByBillingMonthDescIdDesc(branchIdFilter);
            } else {
                fees = studentFeeRepository.findAllByOrderByBillingMonthDescIdDesc();
                if (billingMonth != null && !billingMonth.isBlank()) {
                    String m = billingMonth.trim();
                    fees = fees.stream().filter(f -> f.getBillingMonth().equals(m)).toList();
                }
            }
        }
        return fees.stream().map(StudentFeeResponse::from).toList();
    }

    @Transactional
    public List<StudentFeeResponse> generate(GenerateFeesRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        List<Student> targets;
        if (req.studentId() != null) {
            Student s = studentRepository.findByIdAndActiveTrue(req.studentId())
                    .orElseThrow(() -> ApiException.notFound("Student not found"));
            if (!s.getBranch().getId().equals(branch.getId())) {
                throw ApiException.forbidden("Student belongs to another branch");
            }
            targets = List.of(s);
        } else {
            targets = studentRepository.findByBranchIdAndActiveTrueOrderByIdDesc(branch.getId());
        }

        List<StudentFee> created = new ArrayList<>();
        for (Student student : targets) {
            if (studentFeeRepository.findByStudentIdAndBillingMonth(student.getId(), req.billingMonth()).isPresent()) {
                continue;
            }
            StudentFee fee = StudentFee.builder()
                    .student(student)
                    .branch(branch)
                    .billingMonth(req.billingMonth())
                    .amountDue(req.amountDue())
                    .amountPaid(BigDecimal.ZERO)
                    .status(FeeStatus.PENDING)
                    .dueDate(req.dueDate())
                    .build();
            created.add(studentFeeRepository.save(fee));
        }
        return created.stream().map(StudentFeeResponse::from).toList();
    }

    @Transactional
    public StudentFeeResponse recordPayment(Long feeId, PayFeeRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        StudentFee fee = studentFeeRepository.findById(feeId)
                .orElseThrow(() -> ApiException.notFound("Fee record not found"));
        if (!fee.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Fee record belongs to another branch");
        }
        if (fee.getStatus() == FeeStatus.PAID) {
            throw ApiException.badRequest("This fee invoice is already fully paid");
        }

        BigDecimal newPaid = fee.getAmountPaid().add(req.amount());
        if (newPaid.compareTo(fee.getAmountDue()) > 0) {
            throw ApiException.badRequest("Payment exceeds remaining balance due");
        }

        fee.setAmountPaid(newPaid);
        if (newPaid.compareTo(fee.getAmountDue()) == 0) {
            fee.setStatus(FeeStatus.PAID);
            fee.setPaidAt(LocalDateTime.now());
        } else {
            fee.setStatus(FeeStatus.PARTIAL);
        }
        return StudentFeeResponse.from(studentFeeRepository.save(fee));
    }
}
