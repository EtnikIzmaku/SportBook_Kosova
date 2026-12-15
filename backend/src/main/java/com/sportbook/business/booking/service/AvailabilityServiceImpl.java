package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.TimeSlot;
import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.OperatingSchedule;
import com.sportbook.business.facility.model.ScheduleType;
import com.sportbook.business.facility.service.CourtService;
import com.sportbook.business.facility.service.ScheduleService;
import com.sportbook.data.booking.entity.BookingEntity;
import com.sportbook.data.booking.repository.BookingRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private final BookingRepository bookingRepository;
    private final CourtService courtService;
    private final ScheduleService scheduleService;

    public AvailabilityServiceImpl(
            BookingRepository bookingRepository,
            CourtService courtService,
            ScheduleService scheduleService) {
        this.bookingRepository = bookingRepository;
        this.courtService = courtService;
        this.scheduleService = scheduleService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeSlot> getAvailableSlots(int courtID, LocalDate date) {
        if (courtID <= 0 || date == null) {
            throw new IllegalArgumentException("A valid court and date are required");
        }
        LocalDateTime now = LocalDateTime.now();

        Optional<Court> court = courtService.getCourtDetails(courtID);
        if (court.isEmpty()) {
            throw new RequestedCourtNotFoundException(courtID);
        }
        if (!court.get().isBookable()) {
            return List.of();
        }
        if (date.isBefore(now.toLocalDate())) {
            return List.of();
        }

        List<OperatingSchedule> schedules = scheduleService.getOperatingHours(courtID, date);
        List<Window> available = schedules.stream()
                .filter(schedule -> schedule.getScheduleType() == ScheduleType.REGULAR)
                .map(schedule -> new Window(
                        date.atTime(schedule.getStartTime()),
                        date.atTime(schedule.getEndTime())))
                .map(window -> date.equals(now.toLocalDate()) && window.start().isBefore(now)
                        ? new Window(now, window.end())
                        : window)
                .filter(window -> window.start().isBefore(window.end()))
                .toList();

        List<Window> blocked = new ArrayList<>();
        for (BookingEntity booking : bookingRepository.findActiveOverlappingBookings(
                courtID, date.atStartOfDay(), date.plusDays(1).atStartOfDay())) {
            blocked.add(new Window(booking.getStartDateTime(), booking.getEndDateTime()));
        }

        return subtract(available, blocked).stream()
                .filter(window -> window.start().toLocalDate().equals(date)
                        && window.end().toLocalDate().equals(date))
                .map(window -> new TimeSlot(window.start().toLocalTime(), window.end().toLocalTime()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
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
