package com.tutordesk.api.dto;

import com.tutordesk.api.dto.TimetableDtos.TimetableResponse;

import java.math.BigDecimal;
import java.util.List;

public final class DashboardDtos {
    private DashboardDtos() {}

    public record OwnerDashboardResponse(
            long activeBranches,
            long activeManagers,
            long totalStudents,
            long totalSubjects,
            long pendingVerificationShares,
            BigDecimal verifiedSharesTotal
    ) {}

    public record ManagerDashboardResponse(
            Long branchId,
            String branchName,
            long activeStudents,
            long activeTeachers,
            long activeBatches,
            BigDecimal currentMonthFeesCollected,
            BigDecimal currentMonthFeesPending,
            long pendingSalariesCount
    ) {}

    public record TeacherDashboardResponse(
            String teacherName,
            String branchName,
            long assignedBatches,
            long totalUpcomingTests,
            List<TimetableResponse> todaySchedule
    ) {}
}
