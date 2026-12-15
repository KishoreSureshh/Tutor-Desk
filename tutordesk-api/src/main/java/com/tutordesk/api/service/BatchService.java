package com.tutordesk.api.service;

import com.tutordesk.api.dto.BatchDtos.BatchRequest;
import com.tutordesk.api.dto.BatchDtos.BatchResponse;
import com.tutordesk.api.dto.BatchDtos.EnrollStudentsRequest;
import com.tutordesk.api.dto.StudentDtos.StudentResponse;
import com.tutordesk.api.entity.*;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BatchRepository;
import com.tutordesk.api.repository.StudentRepository;
import com.tutordesk.api.repository.SubjectRepository;
import com.tutordesk.api.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<BatchResponse> list(Long branchIdFilter) {
        User current = currentUserService.requireUser();
        List<Batch> batches;
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            batches = batchRepository.findByBranchIdAndActiveTrueOrderByIdDesc(branch.getId());
        } else if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            batches = batchRepository.findByTeacherIdAndActiveTrueOrderByIdDesc(teacher.getId());
        } else if (branchIdFilter != null) {
            batches = batchRepository.findByBranchIdAndActiveTrueOrderByIdDesc(branchIdFilter);
        } else {
            batches = batchRepository.findByActiveTrueOrderByIdDesc();
        }
        return batches.stream().map(BatchResponse::from).toList();
    }

    @Transactional
    public BatchResponse create(BatchRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> ApiException.notFound("Subject not found"));
        Teacher teacher = resolveBranchTeacher(req.teacherId(), branch.getId());

        Batch batch = Batch.builder()
                .branch(branch)
                .name(req.name().trim())
                .classLevel(req.classLevel())
                .subject(subject)
                .teacher(teacher)
                .academicYear(req.academicYear().trim())
                .active(true)
                .build();
        return BatchResponse.from(batchRepository.save(batch));
    }

    @Transactional
    public BatchResponse update(Long id, BatchRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Batch batch = getActiveBranchBatch(id, branch.getId());
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> ApiException.notFound("Subject not found"));
        Teacher teacher = resolveBranchTeacher(req.teacherId(), branch.getId());

        batch.setName(req.name().trim());
        batch.setClassLevel(req.classLevel());
        batch.setSubject(subject);
        batch.setTeacher(teacher);
        batch.setAcademicYear(req.academicYear().trim());
        return BatchResponse.from(batchRepository.save(batch));
    }

    @Transactional
    public void softDelete(Long id) {
        Branch branch = currentUserService.requireManagerBranch();
        Batch batch = getActiveBranchBatch(id, branch.getId());
        batch.setActive(false);
        batchRepository.save(batch);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listEnrolledStudents(Long batchId) {
        Batch batch = batchRepository.findByIdAndActiveTrue(batchId)
                .orElseThrow(() -> ApiException.notFound("Batch not found"));
        User current = currentUserService.requireUser();
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            if (!batch.getBranch().getId().equals(branch.getId())) {
                throw ApiException.forbidden("Batch belongs to another branch");
            }
        } else if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            if (!batch.getTeacher().getId().equals(teacher.getId())) {
                throw ApiException.forbidden("You are not assigned to this batch");
            }
        }
        return batch.getStudents().stream()
                .filter(Student::isActive)
                .sorted(Comparator.comparing(Student::getFullName))
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional
    public List<StudentResponse> enrollStudents(Long batchId, EnrollStudentsRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Batch batch = getActiveBranchBatch(batchId, branch.getId());

        List<Student> students = studentRepository.findAllById(req.studentIds());
        if (students.size() != req.studentIds().stream().distinct().count()) {
            throw ApiException.badRequest("One or more students were not found");
        }
        for (Student s : students) {
            if (!s.isActive() || !s.getBranch().getId().equals(branch.getId())) {
                throw ApiException.forbidden("All enrolled students must be active in your branch");
            }
            batch.getStudents().add(s);
        }
        batchRepository.save(batch);
        return batch.getStudents().stream()
                .filter(Student::isActive)
                .sorted(Comparator.comparing(Student::getFullName))
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional
    public void removeStudent(Long batchId, Long studentId) {
        Branch branch = currentUserService.requireManagerBranch();
        Batch batch = getActiveBranchBatch(batchId, branch.getId());
        boolean removed = batch.getStudents().removeIf(s -> s.getId().equals(studentId));
        if (!removed) {
            throw ApiException.notFound("Student is not enrolled in this batch");
        }
        batchRepository.save(batch);
    }

    private Batch getActiveBranchBatch(Long batchId, Long branchId) {
        Batch batch = batchRepository.findByIdAndActiveTrue(batchId)
                .orElseThrow(() -> ApiException.notFound("Batch not found"));
        if (!batch.getBranch().getId().equals(branchId)) {
            throw ApiException.forbidden("Batch belongs to another branch");
        }
        return batch;
    }

    private Teacher resolveBranchTeacher(Long teacherId, Long branchId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> ApiException.notFound("Teacher not found"));
        if (!teacher.getBranch().getId().equals(branchId) || !teacher.getUser().isActive()) {
            throw ApiException.badRequest("Teacher must be active and belong to your branch");
        }
        return teacher;
    }
}
