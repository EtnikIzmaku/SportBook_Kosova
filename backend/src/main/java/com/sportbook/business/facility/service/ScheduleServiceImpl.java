package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.OperatingSchedule;
import com.sportbook.business.facility.model.ScheduleType;
import com.sportbook.common.security.User;
import com.sportbook.data.facility.mapper.CourtMapper;
import com.sportbook.data.facility.mapper.OperatingScheduleMapper;
import com.sportbook.data.facility.repository.CourtRepository;
import com.sportbook.data.facility.repository.OperatingScheduleRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private final OperatingScheduleRepository scheduleRepository;
    private final CourtRepository courtRepository;
    private final OperatingScheduleMapper scheduleMapper;
    private final CourtMapper courtMapper;

    public ScheduleServiceImpl(OperatingScheduleRepository scheduleRepository, CourtRepository courtRepository,
                               OperatingScheduleMapper scheduleMapper, CourtMapper courtMapper) {
        this.scheduleRepository = scheduleRepository;
        this.courtRepository = courtRepository;
        this.scheduleMapper = scheduleMapper;
        this.courtMapper = courtMapper;
    }

    @Override
    @Transactional
    public OperatingSchedule defineSchedule(User owner, int courtID, DayOfWeek dayOfWeek, LocalTime startTime,
                                            LocalTime endTime, ScheduleType scheduleType, LocalDate validFrom,
                                            LocalDate validTo, String closureReason) {
        Court court = courtRepository.findById(courtID)
                .map(courtMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + courtID));
        checkOwner(owner, court);
        OperatingSchedule schedule = new OperatingSchedule(court, dayOfWeek, startTime, endTime, scheduleType,
                validFrom, validTo, closureReason);
        checkOverlap(schedule, findSchedules(courtID));
        return scheduleMapper.toModel(scheduleRepository.save(scheduleMapper.toEntity(schedule)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OperatingSchedule> getOperatingHours(int courtID, LocalDate date) {
        if (courtRepository.findById(courtID).isEmpty()) {
            throw new IllegalArgumentException("Court not found: " + courtID);
        }
        if (date == null) {
            return findSchedules(courtID);
        }
        List<OperatingSchedule> applicable = findSchedules(courtID).stream()
                .filter(schedule -> schedule.appliesTo(date))
                .toList();
        List<OperatingSchedule> closures = applicable.stream()
                .filter(schedule -> schedule.getScheduleType() == ScheduleType.CLOSURE)
                .toList();
        return closures.isEmpty() ? applicable : closures;
    }

    @Override
    @Transactional
    public void removeSchedule(User owner, int courtID, int scheduleID) {
        Court court = courtRepository.findById(courtID)
                .map(courtMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + courtID));
        checkOwner(owner, court);
        if (findSchedules(courtID).stream().noneMatch(schedule -> schedule.getScheduleID() == scheduleID)) {
            throw new IllegalArgumentException("Schedule not found: " + scheduleID);
        }
        scheduleRepository.deleteById(scheduleID);
    }

    private List<OperatingSchedule> findSchedules(int courtID) {
        return scheduleRepository.findByCourtID(courtID).stream()
                .map(scheduleMapper::toModel)
                .toList();
    }

    private void checkOwner(User user, Court court) {
        if (!court.getFacility().isOwnedBy(user.userID())) {
            throw new AccessDeniedException("Only the owner can define the schedule of this court");
        }
    }

    private void checkOverlap(OperatingSchedule schedule, List<OperatingSchedule> existing) {
        if (existing.stream().anyMatch(schedule::overlaps)) {
            throw new IllegalArgumentException("The schedule overlaps an existing schedule of this court");
        }
    }
}
