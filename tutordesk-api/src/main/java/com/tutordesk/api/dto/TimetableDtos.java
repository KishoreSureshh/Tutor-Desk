package com.tutordesk.api.dto;

import com.tutordesk.api.entity.Timetable;
import com.tutordesk.api.enums.DayOfWeekCode;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public final class TimetableDtos {
    private TimetableDtos() {}

    public record TimetableRequest(
            @NotNull(message = "Batch is required") Long batchId,
            Long teacherId,
            @NotNull(message = "Day of week is required") DayOfWeekCode dayOfWeek,
            @NotNull(message = "Start time is required") LocalTime startTime,
            @NotNull(message = "End time is required") LocalTime endTime
    ) {}

    public record TimetableResponse(
            Long id,
            Long batchId,
            String batchName,
            Byte classLevel,
            String subjectName,
            Long branchId,
            String branchName,
            Long teacherId,
            String teacherName,
            DayOfWeekCode dayOfWeek,
            LocalTime startTime,
            LocalTime endTime
    ) {
        public static TimetableResponse from(Timetable t) {
            return new TimetableResponse(
                    t.getId(),
                    t.getBatch().getId(),
                    t.getBatch().getName(),
                    t.getBatch().getClassLevel(),
                    t.getBatch().getSubject().getName(),
                    t.getBatch().getBranch().getId(),
                    t.getBatch().getBranch().getName(),
                    t.getTeacher().getId(),
                    t.getTeacher().getUser().getFullName(),
                    t.getDayOfWeek(),
                    t.getStartTime(),
                    t.getEndTime()
            );
        }
    }
}
