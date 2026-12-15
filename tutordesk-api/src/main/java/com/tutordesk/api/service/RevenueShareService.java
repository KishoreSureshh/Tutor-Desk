package com.tutordesk.api.service;

import com.tutordesk.api.dto.FinanceDtos.RevenueShareResponse;
import com.tutordesk.api.dto.FinanceDtos.SubmitShareRequest;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.RevenueShare;
import com.tutordesk.api.entity.StudentFee;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.enums.ShareStatus;
import com.tutordesk.api.enums.ShareType;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.RevenueShareRepository;
import com.tutordesk.api.repository.StudentFeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RevenueShareService {

    private final RevenueShareRepository revenueShareRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<RevenueShareResponse> list(Long branchIdFilter, String billingMonth) {
        User current = currentUserService.requireUser();
        List<RevenueShare> list;
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            list = revenueShareRepository.findByBranchIdOrderByBillingMonthDesc(branch.getId());
        } else if (branchIdFilter != null) {
            list = revenueShareRepository.findByBranchIdOrderByBillingMonthDesc(branchIdFilter);
        } else {
            list = revenueShareRepository.findAllByOrderByBillingMonthDescIdDesc();
        }
        if (billingMonth != null && !billingMonth.isBlank()) {
            String m = billingMonth.trim();
            list = list.stream().filter(rs -> rs.getBillingMonth().equals(m)).toList();
        }
        return list.stream().map(RevenueShareResponse::from).toList();
    }

    @Transactional
    public RevenueShareResponse generate(String billingMonth) {
        Branch branch = currentUserService.requireManagerBranch();
        RevenueShare existing = revenueShareRepository
                .findByBranchIdAndBillingMonth(branch.getId(), billingMonth)
                .orElse(null);

        if (existing != null && existing.getStatus() != ShareStatus.PENDING) {
            return RevenueShareResponse.from(existing);
        }

        BigDecimal expectedAmount;
        if (branch.getShareType() == ShareType.FIXED) {
            expectedAmount = branch.getShareValue().setScale(2, RoundingMode.HALF_UP);
        } else {
            BigDecimal collected = studentFeeRepository
                    .findByBranchIdAndBillingMonthOrderByIdDesc(branch.getId(), billingMonth).stream()
                    .map(StudentFee::getAmountPaid)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            expectedAmount = collected.multiply(branch.getShareValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        }

        RevenueShare share = (existing != null) ? existing : RevenueShare.builder()
                .branch(branch)
                .billingMonth(billingMonth)
                .paidAmount(BigDecimal.ZERO)
                .status(ShareStatus.PENDING)
                .build();
        share.setExpectedAmount(expectedAmount);
        return RevenueShareResponse.from(revenueShareRepository.save(share));
    }

    @Transactional
    public RevenueShareResponse submit(Long id, SubmitShareRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        RevenueShare share = revenueShareRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Revenue share record not found"));
        if (!share.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Revenue share record belongs to another branch");
        }
        if (share.getStatus() == ShareStatus.VERIFIED) {
            throw ApiException.badRequest("Revenue share is already verified by owner");
        }

        share.setPaidAmount(req.paidAmount());
        share.setPaymentRef(req.paymentRef().trim());
        share.setPaidAt(LocalDateTime.now());
        share.setStatus(ShareStatus.SUBMITTED);
        return RevenueShareResponse.from(revenueShareRepository.save(share));
    }

    @Transactional
    public RevenueShareResponse verify(Long id) {
        User owner = currentUserService.requireUser();
        RevenueShare share = revenueShareRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Revenue share record not found"));
        if (share.getStatus() != ShareStatus.SUBMITTED) {
            throw ApiException.badRequest("Only submitted revenue shares can be verified");
        }
        share.setStatus(ShareStatus.VERIFIED);
        share.setVerifiedBy(owner);
        return RevenueShareResponse.from(revenueShareRepository.save(share));
    }
}
