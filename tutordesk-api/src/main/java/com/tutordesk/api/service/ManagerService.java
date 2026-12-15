package com.tutordesk.api.service;

import com.tutordesk.api.dto.ManagerDtos.CreateManagerRequest;
import com.tutordesk.api.dto.ManagerDtos.ManagerResponse;
import com.tutordesk.api.dto.ManagerDtos.UpdateManagerRequest;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BranchRepository;
import com.tutordesk.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ManagerService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    public List<ManagerResponse> getAll() {
        return userRepository.findByRoleOrderByIdDesc(Role.MANAGER).stream()
                .map(u -> ManagerResponse.from(u, branchRepository.findByManagerId(u.getId()).orElse(null)))
                .toList();
    }

    @Transactional
    public ManagerResponse create(CreateManagerRequest req) {
        String email = normalizeBlank(req.email());
        String phone = req.phone().trim();

        if (email != null && userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        if (userRepository.existsByPhone(phone)) {
            throw ApiException.conflict("Phone number is already registered");
        }

        User manager = User.builder()
                .fullName(req.fullName().trim())
                .email(email)
                .phone(phone)
                .passwordHash(passwordEncoder.encode(req.tempPassword()))
                .role(Role.MANAGER)
                .mustResetPassword(true)
                .active(true)
                .build();
        manager = userRepository.save(manager);

        Branch assignedBranch = null;
        if (req.branchId() != null) {
            assignedBranch = assignToBranch(manager, req.branchId());
        }
        return ManagerResponse.from(manager, assignedBranch);
    }

    @Transactional
    public ManagerResponse update(Long id, UpdateManagerRequest req) {
        User manager = userRepository.findByIdAndRole(id, Role.MANAGER)
                .orElseThrow(() -> ApiException.notFound("Manager not found"));

        String email = normalizeBlank(req.email());
        String phone = req.phone().trim();

        if (email != null && !email.equalsIgnoreCase(manager.getEmail()) && userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        if (!phone.equals(manager.getPhone()) && userRepository.existsByPhone(phone)) {
            throw ApiException.conflict("Phone number is already registered");
        }

        manager.setFullName(req.fullName().trim());
        manager.setEmail(email);
        manager.setPhone(phone);
        if (req.active() != null) {
            manager.setActive(req.active());
        }
        manager = userRepository.save(manager);

        Branch currentBranch = branchRepository.findByManagerId(manager.getId()).orElse(null);
        if (currentBranch != null && (req.branchId() == null || !currentBranch.getId().equals(req.branchId()))) {
            currentBranch.setManager(null);
            branchRepository.save(currentBranch);
            currentBranch = null;
        }
        if (req.branchId() != null && (currentBranch == null || !currentBranch.getId().equals(req.branchId()))) {
            currentBranch = assignToBranch(manager, req.branchId());
        }
        return ManagerResponse.from(manager, currentBranch);
    }

    @Transactional
    public void softDelete(Long id) {
        User manager = userRepository.findByIdAndRole(id, Role.MANAGER)
                .orElseThrow(() -> ApiException.notFound("Manager not found"));
        manager.setActive(false);
        userRepository.save(manager);

        branchRepository.findByManagerId(manager.getId()).ifPresent(b -> {
            b.setManager(null);
            branchRepository.save(b);
        });
    }

    private Branch assignToBranch(User manager, Long branchId) {
        Branch branch = branchRepository.findByIdAndActiveTrue(branchId)
                .orElseThrow(() -> ApiException.notFound("Branch not found"));
        if (branch.getManager() != null && !branch.getManager().getId().equals(manager.getId())) {
            throw ApiException.conflict("Selected branch already has an assigned manager");
        }
        branch.setManager(manager);
        return branchRepository.save(branch);
    }

    private String normalizeBlank(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
