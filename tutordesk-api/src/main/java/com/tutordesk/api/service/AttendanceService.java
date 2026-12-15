package com.tutordesk.api.service;

import com.tutordesk.api.dto.AttendanceDtos.*;
import com.tutordesk.api.entity.*;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final StudentAttendanceRepository studentAttendanceRepository;
    private final TeacherAttendanceRepository teacherAttendanceRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<StudentAttendanceResponse> getStudentAttendance(Long batchId, LocalDate date) {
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

        List<StudentAttendance> records = (date != null)
                ? studentAttendanceRepository.findByBatchIdAndAttendanceDate(batchId, date)
                : studentAttendanceRepository.findByBatchIdOrderByAttendanceDateDesc(batchId);
        return records.stream().map(StudentAttendanceResponse::from).toList();
    }

    @Transactional
    public List<StudentAttendanceResponse> markStudentAttendance(MarkStudentAttendanceRequest req) {
        User current = currentUserService.requireUser();
        Batch batch = batchRepository.findByIdAndActiveTrue(req.batchId())
                .orElseThrow(() -> ApiException.notFound("Batch not found"));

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
            LocalDate today = LocalDate.now();
            if (req.attendanceDate().isAfter(today) || req.attendanceDate().isBefore(today.minusDays(1))) {
                throw ApiException.forbidden("Teachers can only mark or edit attendance for today or yesterday");
            }
        } else {
            throw ApiException.forbidden("Only managers or teachers can mark student attendance");
        }

        Set<Long> enrolledIds = batch.getStudents().stream()
                .map(Student::getId)
                .collect(Collectors.toSet());

        List<StudentAttendance> saved = new ArrayList<>();
        for (StudentAttendanceItem item : req.items()) {
            if (!enrolledIds.contains(item.studentId())) {
                throw ApiException.badRequest("Student " + item.studentId() + " is not enrolled in this batch");
            }
            Student student = studentRepository.findByIdAndActiveTrue(item.studentId())
                    .orElseThrow(() -> ApiException.notFound("Student not found: " + item.studentId()));

            StudentAttendance record = studentAttendanceRepository
                    .findByStudentIdAndBatchIdAndAttendanceDate(student.getId(), batch.getId(), req.attendanceDate())
                    .orElseGet(() -> StudentAttendance.builder()
                            .student(student)
                            .batch(batch)
                            .attendanceDate(req.attendanceDate())
                            .build());
            record.setStatus(item.status());
            record.setMarkedBy(current);
            saved.add(studentAttendanceRepository.save(record));
        }
        return saved.stream().map(StudentAttendanceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TeacherAttendanceResponse> getTeacherAttendance(Long branchIdFilter, LocalDate date) {
        User current = currentUserService.requireUser();
        if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            return teacherAttendanceRepository.findByTeacherIdOrderByAttendanceDateDesc(teacher.getId()).stream()
                    .map(TeacherAttendanceResponse::from)
                    .toList();
        }
        Long targetBranchId;
        if (current.getRole() == Role.MANAGER) {
            targetBranchId = currentUserService.requireManagerBranch().getId();
        } else {
            targetBranchId = branchIdFilter;
        }

        List<TeacherAttendance> records;
        if (targetBranchId != null && date != null) {
            records = teacherAttendanceRepository.findByBranchIdAndAttendanceDate(targetBranchId, date);
        } else if (targetBranchId != null) {
            records = teacherAttendanceRepository.findByBranchIdOrderByAttendanceDateDesc(targetBranchId);
        } else {
            records = teacherAttendanceRepository.findAll();
        }
        return records.stream().map(TeacherAttendanceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TeacherAttendanceResponse> getMyTeacherAttendance() {
        Teacher teacher = currentUserService.requireTeacher();
        return teacherAttendanceRepository.findByTeacherIdOrderByAttendanceDateDesc(teacher.getId()).stream()
                .map(TeacherAttendanceResponse::from)
                .toList();
    }

    @Transactional
    public List<TeacherAttendanceResponse> markTeacherAttendance(MarkTeacherAttendanceRequest req) {
        User manager = currentUserService.requireUser();
        Branch branch = currentUserService.requireManagerBranch();

        List<TeacherAttendance> saved = new ArrayList<>();
        for (TeacherAttendanceItem item : req.items()) {
            Teacher teacher = teacherRepository.findById(item.teacherId())
                    .orElseThrow(() -> ApiException.notFound("Teacher not found: " + item.teacherId()));
            if (!teacher.getBranch().getId().equals(branch.getId())) {
                throw ApiException.forbidden("Teacher " + item.teacherId() + " belongs to another branch");
            }
            TeacherAttendance record = teacherAttendanceRepository
                    .findByTeacherIdAndAttendanceDate(teacher.getId(), req.attendanceDate())
                    .orElseGet(() -> TeacherAttendance.builder()
                            .teacher(teacher)
                            .branch(branch)
                            .attendanceDate(req.attendanceDate())
                            .build());
            record.setStatus(item.status());
            record.setMarkedBy(manager);
            saved.add(teacherAttendanceRepository.save(record));
        }
        return saved.stream().map(TeacherAttendanceResponse::from).toList();
    }
}
