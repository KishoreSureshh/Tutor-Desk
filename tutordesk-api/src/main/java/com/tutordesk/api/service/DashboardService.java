package com.tutordesk.api.service;

import com.tutordesk.api.dto.DashboardDtos.ManagerDashboardResponse;
import com.tutordesk.api.dto.DashboardDtos.OwnerDashboardResponse;
import com.tutordesk.api.dto.DashboardDtos.TeacherDashboardResponse;
import com.tutordesk.api.dto.TimetableDtos.TimetableResponse;
import com.tutordesk.api.entity.*;
import com.tutordesk.api.enums.*;
import com.tutordesk.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final BatchRepository batchRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final TeacherSalaryRepository teacherSalaryRepository;
    private final RevenueShareRepository revenueShareRepository;
    private final TimetableRepository timetableRepository;
    private final BatchTestRepository batchTestRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public OwnerDashboardResponse ownerDashboard() {
        long activeBranches = branchRepository.findByActiveTrue().size();
        long activeManagers = userRepository.findByRoleOrderByIdDesc(Role.MANAGER).stream()
                .filter(User::isActive)
                .count();
        long totalStudents = studentRepository.countByActiveTrue();
        long totalSubjects = subjectRepository.count();

        List<RevenueShare> allShares = revenueShareRepository.findAll();
        long pendingVerify = allShares.stream().filter(s -> s.getStatus() == ShareStatus.SUBMITTED).count();
        BigDecimal verifiedTotal = allShares.stream()
                .filter(s -> s.getStatus() == ShareStatus.VERIFIED)
                .map(RevenueShare::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OwnerDashboardResponse(
                activeBranches,
                activeManagers,
                totalStudents,
                totalSubjects,
                pendingVerify,
                verifiedTotal
        );
    }

    @Transactional(readOnly = true)
    public ManagerDashboardResponse managerDashboard() {
        Branch branch = currentUserService.requireManagerBranch();
        String currentMonth = YearMonth.now().toString();

        List<StudentFee> monthFees = studentFeeRepository
                .findByBranchIdAndBillingMonthOrderByIdDesc(branch.getId(), currentMonth);

        BigDecimal collected = monthFees.stream()
                .map(StudentFee::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pending = monthFees.stream()
                .map(f -> f.getAmountDue().subtract(f.getAmountPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long pendingSalaries = teacherSalaryRepository
                .findByBranchIdAndSalaryMonthOrderByIdDesc(branch.getId(), currentMonth).stream()
                .filter(s -> s.getStatus() == SalaryStatus.PENDING)
                .count();

        return new ManagerDashboardResponse(
                branch.getId(),
                branch.getName(),
                studentRepository.countByBranchIdAndActiveTrue(branch.getId()),
                teacherRepository.countByBranchIdAndUserActiveTrue(branch.getId()),
                batchRepository.countByBranchIdAndActiveTrue(branch.getId()),
                collected,
                pending,
                pendingSalaries
        );
    }

    @Transactional(readOnly = true)
    public TeacherDashboardResponse teacherDashboard() {
        Teacher teacher = currentUserService.requireTeacher();
        DayOfWeekCode todayCode = toDayCode(LocalDate.now().getDayOfWeek());

        List<TimetableResponse> todaySchedule = timetableRepository
                .findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(teacher.getId()).stream()
                .filter(t -> t.getDayOfWeek() == todayCode)
                .map(TimetableResponse::from)
                .toList();

        long upcomingTests = batchTestRepository.findByTeacherIdOrderByTestDateDesc(teacher.getId()).stream()
                .filter(bt -> !bt.getTestDate().isBefore(LocalDate.now()))
                .count();

        return new TeacherDashboardResponse(
                teacher.getUser().getFullName(),
                teacher.getBranch().getName(),
                batchRepository.countByTeacherIdAndActiveTrue(teacher.getId()),
                upcomingTests,
                todaySchedule
        );
    }

    private DayOfWeekCode toDayCode(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> DayOfWeekCode.MON;
            case TUESDAY -> DayOfWeekCode.TUE;
            case WEDNESDAY -> DayOfWeekCode.WED;
            case THURSDAY -> DayOfWeekCode.THU;
            case FRIDAY -> DayOfWeekCode.FRI;
            case SATURDAY -> DayOfWeekCode.SAT;
            case SUNDAY -> DayOfWeekCode.SUN;
        };
    }
}
