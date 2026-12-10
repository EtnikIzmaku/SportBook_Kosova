package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.TimeSlot;
import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.OperatingSchedule;
import com.sportbook.business.facility.model.ScheduleType;
import com.sportbook.data.booking.entity.BookingEntity;
import com.sportbook.data.booking.repository.BookingRepository;
import com.sportbook.data.facility.entity.CourtEntity;
import com.sportbook.data.facility.mapper.CourtMapper;
import com.sportbook.data.facility.mapper.OperatingScheduleMapper;
import com.sportbook.data.facility.repository.CourtRepository;
import com.sportbook.data.facility.repository.OperatingScheduleRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;
    private final OperatingScheduleRepository scheduleRepository;
    private final CourtMapper courtMapper;
    private final OperatingScheduleMapper scheduleMapper;

    public AvailabilityServiceImpl(
            BookingRepository bookingRepository,
            CourtRepository courtRepository,
            OperatingScheduleRepository scheduleRepository,
            CourtMapper courtMapper,
            OperatingScheduleMapper scheduleMapper) {
        this.bookingRepository = bookingRepository;
        this.courtRepository = courtRepository;
        this.scheduleRepository = scheduleRepository;
        this.courtMapper = courtMapper;
        this.scheduleMapper = scheduleMapper;
    }

    @Override
    public List<TimeSlot> getAvailableSlots(int courtID, LocalDate date) {
        if (courtID <= 0 || date == null) {
            throw new IllegalArgumentException("A valid court and date are required");
        }

        CourtEntity courtEntity = courtRepository.findById(courtID)
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + courtID));
        Court court = courtMapper.toModel(courtEntity);
        if (!court.isBookable()) {
            return List.of();
        }

        List<OperatingSchedule> schedules = scheduleRepository.findByCourtID(courtID).stream()
                .map(scheduleMapper::toModel)
                .filter(schedule -> schedule.appliesTo(date))
                .toList();

        List<Window> available = schedules.stream()
                .filter(schedule -> schedule.getScheduleType() == ScheduleType.REGULAR)
                .map(schedule -> new Window(
                        date.atTime(schedule.getStartTime()),
                        date.atTime(schedule.getEndTime())))
                .toList();

        List<Window> blocked = new ArrayList<>();
        for (OperatingSchedule schedule : schedules) {
            if (schedule.getScheduleType() == ScheduleType.CLOSURE) {
                LocalDateTime closureStart = schedule.getStartTime() == null
                        ? date.atStartOfDay() : date.atTime(schedule.getStartTime());
                LocalDateTime closureEnd = schedule.getEndTime() == null
                        ? date.plusDays(1).atStartOfDay() : date.atTime(schedule.getEndTime());
                blocked.add(new Window(closureStart, closureEnd));
            }
        }
        for (BookingEntity booking : bookingRepository.findActiveOverlappingBookings(
                courtID, date.atStartOfDay(), date.plusDays(1).atStartOfDay())) {
            blocked.add(new Window(booking.getStartDateTime(), booking.getEndDateTime()));
        }

        List<Window> free = subtract(available, blocked);
        return free.stream()
                .filter(window -> window.start().toLocalDate().equals(date)
                        && window.end().toLocalDate().equals(date))
                .map(window -> new TimeSlot(window.start().toLocalTime(), window.end().toLocalTime()))
                .toList();
    }

    @Override
    public boolean isAvailable(int courtID, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Requested end must be after requested start");
        }
        if (!start.toLocalDate().equals(end.minusNanos(1).toLocalDate())) {
            return false;
        }

        return getAvailableSlots(courtID, start.toLocalDate()).stream()
                .anyMatch(slot -> !start.toLocalTime().isBefore(slot.getStartTime())
                        && !end.toLocalTime().isAfter(slot.getEndTime()));
    }

    private List<Window> subtract(List<Window> source, List<Window> blocked) {
        List<Window> result = new ArrayList<>(source);
        for (Window block : blocked) {
            List<Window> next = new ArrayList<>();
            for (Window window : result) {
                if (!window.start().isBefore(block.end()) || !window.end().isAfter(block.start())) {
                    next.add(window);
                    continue;
                }
                if (window.start().isBefore(block.start())) {
                    next.add(new Window(window.start(), block.start()));
                }
                if (window.end().isAfter(block.end())) {
                    next.add(new Window(block.end(), window.end()));
                }
            }
            result = next;
        }
        result.sort(Comparator.comparing(Window::start));
        return result;
    }

    private record Window(LocalDateTime start, LocalDateTime end) {
    }
}
