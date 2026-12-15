package com.tutordesk.api.service;

import com.tutordesk.api.dto.FinanceDtos.TeacherSalaryResponse;
import com.tutordesk.api.entity.*;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.enums.SalaryStatus;
import com.tutordesk.api.enums.SalaryType;
import com.tutordesk.api.enums.TeacherAttendanceStatus;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.TeacherAttendanceRepository;
import com.tutordesk.api.repository.TeacherRepository;
import com.tutordesk.api.repository.TeacherSalaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherSalaryService {

    private final TeacherSalaryRepository teacherSalaryRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherAttendanceRepository teacherAttendanceRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<TeacherSalaryResponse> list(Long branchIdFilter, String salaryMonth) {
        User current = currentUserService.requireUser();
        List<TeacherSalary> list;
        if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            list = (salaryMonth != null && !salaryMonth.isBlank())
                    ? teacherSalaryRepository.findByBranchIdAndSalaryMonthOrderByIdDesc(branch.getId(), salaryMonth.trim())
                    : teacherSalaryRepository.findByBranchIdOrderBySalaryMonthDescIdDesc(branch.getId());
        } else {
            if (branchIdFilter != null && salaryMonth != null && !salaryMonth.isBlank()) {
                list = teacherSalaryRepository.findByBranchIdAndSalaryMonthOrderByIdDesc(branchIdFilter, salaryMonth.trim());
            } else if (branchIdFilter != null) {
                list = teacherSalaryRepository.findByBranchIdOrderBySalaryMonthDescIdDesc(branchIdFilter);
            } else {
                list = teacherSalaryRepository.findAllByOrderBySalaryMonthDescIdDesc();
                if (salaryMonth != null && !salaryMonth.isBlank()) {
                    String m = salaryMonth.trim();
                    list = list.stream().filter(s -> s.getSalaryMonth().equals(m)).toList();
                }
            }
        }
        return list.stream().map(TeacherSalaryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TeacherSalaryResponse> listMy() {
        Teacher teacher = currentUserService.requireTeacher();
        return teacherSalaryRepository.findByTeacherIdOrderBySalaryMonthDescIdDesc(teacher.getId()).stream()
                .map(TeacherSalaryResponse::from)
                .toList();
    }

    @Transactional
    public List<TeacherSalaryResponse> generate(String monthStr) {
        Branch branch = currentUserService.requireManagerBranch();
        YearMonth ym = YearMonth.parse(monthStr);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        int daysInMonth = ym.lengthOfMonth();

        List<Teacher> teachers = teacherRepository.findByBranchIdAndUserActiveTrueOrderByIdDesc(branch.getId());
        List<TeacherSalary> result = new ArrayList<>();

        for (Teacher teacher : teachers) {
            TeacherSalary existing = teacherSalaryRepository
                    .findByTeacherIdAndSalaryMonth(teacher.getId(), monthStr)
                    .orElse(null);

            if (existing != null && existing.getStatus() == SalaryStatus.PAID) {
                result.add(existing);
                continue;
            }

            List<TeacherAttendance> attendance = teacherAttendanceRepository
                    .findByTeacherIdAndAttendanceDateBetweenOrderByAttendanceDateDesc(teacher.getId(), start, end);

            double effectiveDays = 0.0;
            for (TeacherAttendance ta : attendance) {
                if (ta.getStatus() == TeacherAttendanceStatus.PRESENT) {
                    effectiveDays += 1.0;
                } else if (ta.getStatus() == TeacherAttendanceStatus.HALF_DAY) {
                    effectiveDays += 0.5;
                }
            }

            BigDecimal netAmount = computeNetAmount(teacher, effectiveDays, daysInMonth);
            TeacherSalary salary = (existing != null) ? existing : TeacherSalary.builder()
                    .teacher(teacher)
                    .branch(branch)
                    .salaryMonth(monthStr)
                    .status(SalaryStatus.PENDING)
                    .build();
            salary.setDaysPresent((int) Math.round(effectiveDays));
            salary.setNetAmount(netAmount);
            result.add(teacherSalaryRepository.save(salary));
        }
        return result.stream().map(TeacherSalaryResponse::from).toList();
    }

    @Transactional
    public TeacherSalaryResponse markPaid(Long id) {
        Branch branch = currentUserService.requireManagerBranch();
        TeacherSalary salary = teacherSalaryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Salary record not found"));
        if (!salary.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Salary record belongs to another branch");
        }
        if (salary.getStatus() == SalaryStatus.PAID) {
            throw ApiException.badRequest("Salary is already marked as paid");
        }
        salary.setStatus(SalaryStatus.PAID);
        salary.setPaidAt(LocalDateTime.now());
        return TeacherSalaryResponse.from(teacherSalaryRepository.save(salary));
    }

    private BigDecimal computeNetAmount(Teacher teacher, double effectiveDays, int daysInMonth) {
        BigDecimal base = teacher.getBaseSalary();
        if (teacher.getSalaryType() == SalaryType.FIXED_MONTHLY) {
            return base.setScale(2, RoundingMode.HALF_UP);
        }
        if (teacher.getSalaryType() == SalaryType.PER_SESSION) {
            return base.multiply(BigDecimal.valueOf(effectiveDays)).setScale(2, RoundingMode.HALF_UP);
        }
        return base.multiply(BigDecimal.valueOf(effectiveDays))
                .divide(BigDecimal.valueOf(daysInMonth), 2, RoundingMode.HALF_UP);
    }
}
