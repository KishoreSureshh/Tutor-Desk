package com.tutordesk.api.service;

import com.tutordesk.api.dto.TeacherDtos.CreateTeacherRequest;
import com.tutordesk.api.dto.TeacherDtos.TeacherResponse;
import com.tutordesk.api.dto.TeacherDtos.UpdateTeacherRequest;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.Subject;
import com.tutordesk.api.entity.Teacher;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.enums.SalaryType;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.SubjectRepository;
import com.tutordesk.api.repository.TeacherRepository;
import com.tutordesk.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<TeacherResponse> list(Long branchIdFilter) {
        User current = currentUserService.requireUser();
        List<Teacher> teachers;
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            teachers = teacherRepository.findByBranchIdOrderByIdDesc(branch.getId());
        } else if (branchIdFilter != null) {
            teachers = teacherRepository.findByBranchIdOrderByIdDesc(branchIdFilter);
        } else {
            teachers = teacherRepository.findAllByOrderByIdDesc();
        }
        return teachers.stream().map(TeacherResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TeacherResponse getOwnProfile() {
        return TeacherResponse.from(currentUserService.requireTeacher());
    }

    @Transactional
    public TeacherResponse create(CreateTeacherRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        String email = normalizeBlank(req.email());
        String phone = req.phone().trim();

        if (email != null && userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        if (userRepository.existsByPhone(phone)) {
            throw ApiException.conflict("Phone number is already registered");
        }

        User user = User.builder()
                .fullName(req.fullName().trim())
                .email(email)
                .phone(phone)
                .passwordHash(passwordEncoder.encode(req.tempPassword()))
                .role(Role.TEACHER)
                .mustResetPassword(true)
                .active(true)
                .build();
        user = userRepository.save(user);

        Teacher teacher = Teacher.builder()
                .user(user)
                .branch(branch)
                .salaryType(req.salaryType() != null ? req.salaryType() : SalaryType.FIXED_MONTHLY)
                .baseSalary(req.baseSalary() != null ? req.baseSalary() : BigDecimal.ZERO)
                .joinedDate(req.joinedDate() != null ? req.joinedDate() : LocalDate.now())
                .subjects(resolveSubjects(req.subjectIds()))
                .build();

        return TeacherResponse.from(teacherRepository.save(teacher));
    }

    @Transactional
    public TeacherResponse update(Long id, UpdateTeacherRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Teacher not found"));

        if (!teacher.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Teacher belongs to another branch");
        }

        User user = teacher.getUser();
        String email = normalizeBlank(req.email());
        String phone = req.phone().trim();

        if (email != null && !email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        if (!phone.equals(user.getPhone()) && userRepository.existsByPhone(phone)) {
            throw ApiException.conflict("Phone number is already registered");
        }

        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        if (req.active() != null) {
            user.setActive(req.active());
        }
        userRepository.save(user);

        if (req.salaryType() != null) {
            teacher.setSalaryType(req.salaryType());
        }
        if (req.baseSalary() != null) {
            teacher.setBaseSalary(req.baseSalary());
        }
        if (req.joinedDate() != null) {
            teacher.setJoinedDate(req.joinedDate());
        }
        if (req.subjectIds() != null) {
            teacher.setSubjects(resolveSubjects(req.subjectIds()));
        }
        return TeacherResponse.from(teacherRepository.save(teacher));
    }

    @Transactional
    public void softDelete(Long id) {
        Branch branch = currentUserService.requireManagerBranch();
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Teacher not found"));

        if (!teacher.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Teacher belongs to another branch");
        }
        teacher.getUser().setActive(false);
        userRepository.save(teacher.getUser());
    }

    private Set<Subject> resolveSubjects(List<Long> subjectIds) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Subject> found = subjectRepository.findAllById(subjectIds);
        if (found.size() != new HashSet<>(subjectIds).size()) {
            throw ApiException.badRequest("One or more selected subjects do not exist");
        }
        return new HashSet<>(found);
    }

    private String normalizeBlank(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
