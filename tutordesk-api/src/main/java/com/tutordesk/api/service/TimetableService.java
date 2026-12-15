package com.tutordesk.api.service;

import com.tutordesk.api.dto.TimetableDtos.TimetableRequest;
import com.tutordesk.api.dto.TimetableDtos.TimetableResponse;
import com.tutordesk.api.entity.*;
import com.tutordesk.api.enums.DayOfWeekCode;
import com.tutordesk.api.enums.Role;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BatchRepository;
import com.tutordesk.api.repository.TeacherRepository;
import com.tutordesk.api.repository.TimetableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final BatchRepository batchRepository;
    private final TeacherRepository teacherRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<TimetableResponse> list(Long branchIdFilter, Long batchIdFilter) {
        User current = currentUserService.requireUser();
        List<Timetable> slots;
        if (current.getRole() == Role.TEACHER) {
            Teacher teacher = currentUserService.requireTeacher();
            slots = timetableRepository.findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(teacher.getId());
        } else if (current.getRole() == Role.MANAGER) {
            Branch branch = currentUserService.requireManagerBranch();
            if (batchIdFilter != null) {
                Batch batch = batchRepository.findByIdAndActiveTrue(batchIdFilter)
                        .orElseThrow(() -> ApiException.notFound("Batch not found"));
                if (!batch.getBranch().getId().equals(branch.getId())) {
                    throw ApiException.forbidden("Batch belongs to another branch");
                }
                slots = timetableRepository.findByBatchIdOrderByDayOfWeekAscStartTimeAsc(batchIdFilter);
            } else {
                slots = timetableRepository.findByBatchBranchIdOrderByDayOfWeekAscStartTimeAsc(branch.getId());
            }
        } else {
            if (batchIdFilter != null) {
                slots = timetableRepository.findByBatchIdOrderByDayOfWeekAscStartTimeAsc(batchIdFilter);
            } else if (branchIdFilter != null) {
                slots = timetableRepository.findByBatchBranchIdOrderByDayOfWeekAscStartTimeAsc(branchIdFilter);
            } else {
                slots = timetableRepository.findAll();
            }
        }
        return slots.stream().map(TimetableResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TimetableResponse> listMy() {
        Teacher teacher = currentUserService.requireTeacher();
        return timetableRepository.findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(teacher.getId()).stream()
                .map(TimetableResponse::from)
                .toList();
    }

    @Transactional
    public TimetableResponse create(TimetableRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Batch batch = batchRepository.findByIdAndActiveTrue(req.batchId())
                .orElseThrow(() -> ApiException.notFound("Batch not found"));
        if (!batch.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Batch belongs to another branch");
        }
        Teacher teacher = resolveTeacher(req.teacherId(), batch, branch.getId());
        validateSlot(null, teacher.getId(), req.dayOfWeek(), req.startTime(), req.endTime());

        Timetable tt = Timetable.builder()
                .batch(batch)
                .teacher(teacher)
                .dayOfWeek(req.dayOfWeek())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .build();
        return TimetableResponse.from(timetableRepository.save(tt));
    }

    @Transactional
    public TimetableResponse update(Long id, TimetableRequest req) {
        Branch branch = currentUserService.requireManagerBranch();
        Timetable tt = timetableRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Timetable slot not found"));
        if (!tt.getBatch().getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Timetable slot belongs to another branch");
        }
        Batch batch = batchRepository.findByIdAndActiveTrue(req.batchId())
                .orElseThrow(() -> ApiException.notFound("Batch not found"));
        if (!batch.getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Batch belongs to another branch");
        }
        Teacher teacher = resolveTeacher(req.teacherId(), batch, branch.getId());
        validateSlot(id, teacher.getId(), req.dayOfWeek(), req.startTime(), req.endTime());

        tt.setBatch(batch);
        tt.setTeacher(teacher);
        tt.setDayOfWeek(req.dayOfWeek());
        tt.setStartTime(req.startTime());
        tt.setEndTime(req.endTime());
        return TimetableResponse.from(timetableRepository.save(tt));
    }

    @Transactional
    public void delete(Long id) {
        Branch branch = currentUserService.requireManagerBranch();
        Timetable tt = timetableRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Timetable slot not found"));
        if (!tt.getBatch().getBranch().getId().equals(branch.getId())) {
            throw ApiException.forbidden("Timetable slot belongs to another branch");
        }
        timetableRepository.delete(tt);
    }

    private Teacher resolveTeacher(Long teacherId, Batch batch, Long branchId) {
        if (teacherId == null) {
            return batch.getTeacher();
        }
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> ApiException.notFound("Teacher not found"));
        if (!teacher.getBranch().getId().equals(branchId)) {
            throw ApiException.badRequest("Teacher must belong to your branch");
        }
        return teacher;
    }

    private void validateSlot(Long excludeId, Long teacherId, DayOfWeekCode day, LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw ApiException.badRequest("Start time must be before end time");
        }
        List<Timetable> sameDay = timetableRepository.findByTeacherIdAndDayOfWeek(teacherId, day);
        for (Timetable existing : sameDay) {
            if (excludeId != null && existing.getId().equals(excludeId)) {
                continue;
            }
            boolean overlaps = existing.getStartTime().isBefore(end) && start.isBefore(existing.getEndTime());
            if (overlaps) {
                throw ApiException.conflict("Teacher already has a class scheduled from "
                        + existing.getStartTime() + " to " + existing.getEndTime() + " on " + day);
            }
        }
    }
}
