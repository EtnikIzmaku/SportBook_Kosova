package com.sportbook.presentation.facility.controller;

import com.sportbook.business.facility.model.OperatingSchedule;
import com.sportbook.business.facility.model.ScheduleType;
import com.sportbook.business.facility.service.ScheduleService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.facility.dto.ScheduleRequest;
import com.sportbook.presentation.facility.dto.ScheduleResponse;
import jakarta.validation.Valid;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courts/{courtID}/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final CurrentUser currentUser;

    public ScheduleController(ScheduleService scheduleService, CurrentUser currentUser) {
        this.scheduleService = scheduleService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleResponse defineSchedule(@PathVariable int courtID, @Valid @RequestBody ScheduleRequest request) {
        OperatingSchedule schedule = scheduleService.defineSchedule(currentUser.getCurrentUser(), courtID,
                request.dayOfWeek() == null ? null : DayOfWeek.valueOf(request.dayOfWeek()),
                request.startTime(), request.endTime(), ScheduleType.valueOf(request.scheduleType()),
                request.validFrom(), request.validTo(), request.closureReason());
        return ScheduleResponse.from(schedule);
    }

    @GetMapping
    public List<ScheduleResponse> getOperatingHours(@PathVariable int courtID,
                                                    @RequestParam(required = false) LocalDate date) {
        return scheduleService.getOperatingHours(courtID, date).stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    @DeleteMapping("/{scheduleID}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSchedule(@PathVariable int courtID, @PathVariable int scheduleID) {
        scheduleService.removeSchedule(currentUser.getCurrentUser(), courtID, scheduleID);
    }
}
