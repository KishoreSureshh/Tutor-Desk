package com.tutordesk.api.service;

import com.tutordesk.api.dto.AssessmentDtos.*;
import com.tutordesk.api.entity.*;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BatchTestService {

    private final BatchTestRepository batchTestRepository;
    private final BatchRepository batchRepository;
    private final MasterTestRepository masterTestRepository;
    private final StudentMarkRepository studentMarkRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<BatchTestResponse> list(Long branchIdFilter, Long batchIdFilter) {
        User current = currentUserService.requireUser();
        List<BatchTest> tests;
        if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            tests = (batchIdFilter != null)
                    ? batchTestRepository.findByBatchIdOrderByTestDateDesc(batchIdFilter).stream()
                            .filter(bt -> bt.getTeacher().getId().equals(teacher.getId()))
                            .toList()
                    : batchTestRepository.findByTeacherIdOrderByTestDateDesc(teacher.getId());
        } else if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            tests = (batchIdFilter != null)
                    ? batchTestRepository.findByBatchIdOrderByTestDateDesc(batchIdFilter).stream()
                            .filter(bt -> bt.getBatch().getBranch().getId().equals(branch.getId()))
                            .toList()
                    : batchTestRepository.findByBatchBranchIdOrderByTestDateDesc(branch.getId());
        } else {
            if (batchIdFilter != null) {
                tests = batchTestRepository.findByBatchIdOrderByTestDateDesc(batchIdFilter);
            } else if (branchIdFilter != null) {
                tests = batchTestRepository.findByBatchBranchIdOrderByTestDateDesc(branchIdFilter);
            } else {
                tests = batchTestRepository.findAllByOrderByTestDateDesc();
            }
        }
        return tests.stream().map(BatchTestResponse::from).toList();
    }

    @Transactional
    public BatchTestResponse create(BatchTestRequest req) {
        Teacher teacher = currentUserService.requireTeacher();
        Batch batch = batchRepository.findByIdAndActiveTrue(req.batchId())
                .orElseThrow(() -> ApiException.notFound("Batch not found"));
        if (!batch.getTeacher().getId().equals(teacher.getId())) {
            throw ApiException.forbidden("You are not assigned to this batch");
        }

        MasterTest master = null;
        if (req.masterTestId() != null) {
            master = masterTestRepository.findById(req.masterTestId())
                    .orElseThrow(() -> ApiException.notFound("Master test not found"));
        }

        String title = (req.title() != null && !req.title().isBlank())
                ? req.title().trim()
                : (master != null ? master.getTitle() : null);
        if (title == null) {
            throw ApiException.badRequest("Title is required");
        }

        Integer totalMarks = req.totalMarks() != null
                ? req.totalMarks()
                : (master != null ? master.getTotalMarks() : null);
        if (totalMarks == null || totalMarks <= 0) {
            throw ApiException.badRequest("Total marks must be positive");
        }

        BatchTest bt = BatchTest.builder()
                .batch(batch)
                .masterTest(master)
                .teacher(teacher)
                .title(title)
                .testDate(req.testDate())
                .totalMarks(totalMarks)
                .build();
        return BatchTestResponse.from(batchTestRepository.save(bt));
    }

    @Transactional
    public BatchTestResponse update(Long id, BatchTestRequest req) {
        Teacher teacher = currentUserService.requireTeacher();
        BatchTest bt = batchTestRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Batch test not found"));
        if (!bt.getTeacher().getId().equals(teacher.getId())) {
            throw ApiException.forbidden("You can only edit your own batch tests");
        }
        if (req.title() == null || req.title().isBlank()) {
            throw ApiException.badRequest("Title is required");
        }
        if (req.totalMarks() == null || req.totalMarks() <= 0) {
            throw ApiException.badRequest("Total marks must be positive");
        }
        bt.setTitle(req.title().trim());
        bt.setTestDate(req.testDate());
        bt.setTotalMarks(req.totalMarks());
        return BatchTestResponse.from(batchTestRepository.save(bt));
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = currentUserService.requireTeacher();
        BatchTest bt = batchTestRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Batch test not found"));
        if (!bt.getTeacher().getId().equals(teacher.getId())) {
            throw ApiException.forbidden("You can only delete your own batch tests");
        }
        List<StudentMark> marks = studentMarkRepository.findByBatchTestIdOrderByIdAsc(id);
        studentMarkRepository.deleteAll(marks);
        batchTestRepository.delete(bt);
    }

    @Transactional(readOnly = true)
    public List<StudentMarkResponse> getMarks(Long testId) {
        BatchTest bt = batchTestRepository.findById(testId)
                .orElseThrow(() -> ApiException.notFound("Batch test not found"));
        User current = currentUserService.requireUser();
        if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            if (!bt.getTeacher().getId().equals(teacher.getId())) {
                throw ApiException.forbidden("You are not assigned to this test");
            }
        } else if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            if (!bt.getBatch().getBranch().getId().equals(branch.getId())) {
                throw ApiException.forbidden("Test belongs to another branch");
            }
        }
        return studentMarkRepository.findByBatchTestIdOrderByIdAsc(testId).stream()
                .map(StudentMarkResponse::from)
                .toList();
    }

    @Transactional
    public List<StudentMarkResponse> saveMarks(Long testId, SaveMarksRequest req) {
        Teacher teacher = currentUserService.requireTeacher();
        BatchTest bt = batchTestRepository.findById(testId)
                .orElseThrow(() -> ApiException.notFound("Batch test not found"));
        if (!bt.getTeacher().getId().equals(teacher.getId())) {
            throw ApiException.forbidden("You can only enter marks for your own batch tests");
        }

        Set<Long> enrolledIds = bt.getBatch().getStudents().stream()
                .map(Student::getId)
                .collect(Collectors.toSet());

        BigDecimal maxMarks = BigDecimal.valueOf(bt.getTotalMarks());
        BigDecimal passCutoff = maxMarks.multiply(new BigDecimal("0.35"));

        List<StudentMark> saved = new ArrayList<>();
        for (StudentMarkItem item : req.items()) {
            if (!enrolledIds.contains(item.studentId())) {
                throw ApiException.badRequest("Student " + item.studentId() + " is not enrolled in this batch");
            }
            if (item.marksObtained().compareTo(maxMarks) > 0) {
                throw ApiException.badRequest("Marks obtained cannot exceed total marks (" + bt.getTotalMarks() + ")");
            }
            Student student = studentRepository.findByIdAndActiveTrue(item.studentId())
                    .orElseThrow(() -> ApiException.notFound("Student not found: " + item.studentId()));

            boolean isPassed = item.passed() != null
                    ? item.passed()
                    : item.marksObtained().compareTo(passCutoff) >= 0;

            StudentMark mark = studentMarkRepository.findByBatchTestIdAndStudentId(testId, student.getId())
                    .orElseGet(() -> StudentMark.builder()
                            .batchTest(bt)
                            .student(student)
                            .build());
            mark.setMarksObtained(item.marksObtained());
            mark.setPassed(isPassed);
            mark.setRemarks(item.remarks() != null ? item.remarks().trim() : null);
            saved.add(studentMarkRepository.save(mark));
        }
        return saved.stream().map(StudentMarkResponse::from).toList();
    }
}
