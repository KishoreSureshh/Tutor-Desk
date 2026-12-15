package com.tutordesk.api.service;

import com.tutordesk.api.dto.BranchDtos.BranchRequest;
import com.tutordesk.api.dto.BranchDtos.BranchResponse;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.ShareType;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final CurrentUserService currentUserService;

    public List<BranchResponse> getAllActive() {
        return branchRepository.findByActiveTrue().stream()
                .map(BranchResponse::from)
                .toList();
    }

    public BranchResponse getById(Long id) {
        Branch branch = branchRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Branch not found"));
        return BranchResponse.from(branch);
    }

    public BranchResponse getMyBranch() {
        User user = currentUserService.requireUser();
        Branch branch = currentUserService.resolveBranch(user)
                .orElseThrow(() -> ApiException.notFound("No active branch assigned to your account"));
        return BranchResponse.from(branch);
    }

    @Transactional
    public BranchResponse create(BranchRequest req) {
        ShareType type = req.shareType() != null ? req.shareType() : ShareType.PERCENTAGE;
        BigDecimal value = req.shareValue() != null ? req.shareValue() : BigDecimal.ZERO;
        validateShareValue(type, value);

        Branch branch = Branch.builder()
                .name(req.name().trim())
                .address(req.address() != null ? req.address().trim() : null)
                .shareType(type)
                .shareValue(value)
                .active(true)
                .build();
        return BranchResponse.from(branchRepository.save(branch));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest req) {
        Branch branch = branchRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Branch not found"));

        ShareType type = req.shareType() != null ? req.shareType() : branch.getShareType();
        BigDecimal value = req.shareValue() != null ? req.shareValue() : branch.getShareValue();
        validateShareValue(type, value);

        branch.setName(req.name().trim());
        branch.setAddress(req.address() != null ? req.address().trim() : null);
        branch.setShareType(type);
        branch.setShareValue(value);
        return BranchResponse.from(branchRepository.save(branch));
    }

    @Transactional
    public void softDelete(Long id) {
        Branch branch = branchRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Branch not found"));
        branch.setActive(false);
        branch.setManager(null);
        branchRepository.save(branch);
    }

    private void validateShareValue(ShareType type, BigDecimal value) {
        if (type == ShareType.PERCENTAGE && value.compareTo(new BigDecimal("100")) > 0) {
            throw ApiException.badRequest("Percentage share value cannot exceed 100");
        }
    }
}
