package com.tutordesk.api.service;

import com.tutordesk.api.dto.StudentDtos.StudentRequest;
import com.tutordesk.api.dto.StudentDtos.StudentResponse;
import com.tutordesk.api.entity.Batch;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.Student;
import com.tutordesk.api.entity.Teacher;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BatchRepository;
import com.tutordesk.api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<StudentResponse> list(Long branchIdFilter) {
        User current = currentUserService.requireUser();
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            return studentRepository.findByBranchIdAndActiveTrueOrderByIdDesc(branch.getId()).stream()
                    .map(StudentResponse::from)
                    .toList();
        }
        if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            Map<Long, Student> assigned = new LinkedHashMap<>();
            for (Batch batch : batchRepository.findByTeacherIdAndActiveTrueOrderByIdDesc(teacher.getId())) {
                for (Student s : batch.getStudents()) {
                    if (s.isActive()) {
                        assigned.putIfAbsent(s.getId(), s);
                    }
                }
            }
            return assigned.values().stream()
                    .sorted(Comparator.comparing(Student::getFullName))
                    .map(StudentResponse::from)
                    .toList();
        }
        List<Student> list = (branchIdFilter != null)
                ? studentRepository.findByBranchIdAndActiveTrueOrderByIdDesc(branchIdFilter)
                : studentRepository.findByActiveTrueOrderByIdDesc();
        return list.stream().map(StudentResponse::from).toList();
    }

    @Transactional
    public StudentResponse create(StudentRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Student student = Student.builder()
                .branch(branch)
                .fullName(req.fullName().trim())
                .classLevel(req.classLevel())
                .guardianPhone(req.guardianPhone().trim())
                .active(true)
                .build();
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Student student = studentRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Student not found"));
        if (!student.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Student belongs to another branch");
        }
        student.setFullName(req.fullName().trim());
        student.setClassLevel(req.classLevel());
        student.setGuardianPhone(req.guardianPhone().trim());
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public void softDelete(Long id) {
        Branch branch = currentUserService.requireManagerBranch();
        Student student = studentRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Student not found"));
        if (!student.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Student belongs to another branch");
        }
        student.setActive(false);
        studentRepository.save(student);
    }
}
