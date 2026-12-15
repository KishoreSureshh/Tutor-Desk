package com.tutordesk.api.repository;

import com.tutordesk.api.entity.Timetable;
import com.tutordesk.api.enums.DayOfWeekCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findByBatchIdOrderByDayOfWeekAscStartTimeAsc(Long batchId);
    List<Timetable> findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(Long teacherId);
    List<Timetable> findByBatchBranchIdOrderByDayOfWeekAscStartTimeAsc(Long branchId);
    List<Timetable> findByTeacherIdAndDayOfWeek(Long teacherId, DayOfWeekCode dayOfWeek);
}
