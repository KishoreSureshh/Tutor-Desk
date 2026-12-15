package com.tutordesk.api.repository;

import com.tutordesk.api.entity.RevenueShare;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RevenueShareRepository extends JpaRepository<RevenueShare, Long> {
    Optional<RevenueShare> findByBranchIdAndBillingMonth(Long branchId, String billingMonth);
    List<RevenueShare> findByBranchIdOrderByBillingMonthDesc(Long branchId);
    List<RevenueShare> findAllByOrderByBillingMonthDescIdDesc();
}
