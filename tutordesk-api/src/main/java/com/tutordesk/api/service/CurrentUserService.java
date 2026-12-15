package com.tutordesk.api.service;

import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.Teacher;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BranchRepository;
import com.tutordesk.api.repository.TeacherRepository;
import com.tutordesk.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Resolves the authenticated user and their tenant scope (Branch or Teacher)
 * strictly from the verified JWT principal—never from client request bodies.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final TeacherRepository teacherRepository;

    public User requireUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw ApiException.forbidden("Authentication required");
        }
        Long userId;
        try {
            userId = Long.parseLong(auth.getName());
        } catch (NumberFormatException e) {
            throw ApiException.forbidden("Invalid user principal");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User account not found"));
        if (!user.isActive()) {
            throw ApiException.forbidden("Account is deactivated");
        }
        return user;
    }

    public Branch requireManagerBranch() {
        User user = requireUser();
        if (user.getRole() != Role.MANAGER) {
            throw ApiException.forbidden("Manager role required");
        }
        return branchRepository.findByManagerIdAndActiveTrue(user.getId())
                .orElseThrow(() -> ApiException.forbidden("No active branch assigned to this manager"));
    }

    public Teacher requireTeacher() {
        User user = requireUser();
        if (user.getRole() != Role.TEACHER) {
            throw ApiException.forbidden("Teacher role required");
        }
        return teacherRepository.findByUserId(user.getId())
                .orElseThrow(() -> ApiException.forbidden("Teacher profile not found"));
    }

    public Optional<Branch> resolveBranch(User user) {
        if (user.getRole() == Role.MANAGER) {
            return branchRepository.findByManagerIdAndActiveTrue(user.getId());
        }
        if (user.getRole() == Role.TEACHER) {
            return teacherRepository.findByUserId(user.getId()).map(Teacher::getBranch);
        }
        return Optional.empty();
    }
}
