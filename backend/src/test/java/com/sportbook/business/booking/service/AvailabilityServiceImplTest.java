package com.sportbook.business.booking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AvailabilityServiceImplTest {

    private static final int COURT_ID = 8;
    private static final LocalDate DATE = LocalDate.of(2030, 5, 6);

    private BookingRepository bookingRepository;
    private CourtService courtService;
    private ScheduleService scheduleService;
    private AvailabilityServiceImpl availabilityService;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        courtService = mock(CourtService.class);
        scheduleService = mock(ScheduleService.class);
        availabilityService = new AvailabilityServiceImpl(bookingRepository, courtService, scheduleService);

        Court court = mock(Court.class);
        when(court.isBookable()).thenReturn(true);
        when(courtService.getCourtDetails(COURT_ID)).thenReturn(Optional.of(court));

        OperatingSchedule regularSchedule = mock(OperatingSchedule.class);
        when(regularSchedule.getScheduleType()).thenReturn(ScheduleType.REGULAR);
        when(regularSchedule.getStartTime()).thenReturn(LocalTime.of(9, 0));
        when(regularSchedule.getEndTime()).thenReturn(LocalTime.of(17, 0));
        when(scheduleService.getOperatingHours(COURT_ID, DATE)).thenReturn(List.of(regularSchedule));
    }

    @Test
    void returnsWholeOperatingWindowWhenThereAreNoBookings() {
        givenNoBookings();

        List<TimeSlot> slots = availabilityService.getAvailableSlots(COURT_ID, DATE);

        assertEquals(1, slots.size());
        assertEquals(LocalTime.of(9, 0), slots.getFirst().getStartTime());
        assertEquals(LocalTime.of(17, 0), slots.getFirst().getEndTime());
    }

    @Test
    void removesActiveBookingFromOperatingWindow() {
        BookingEntity booking = activeBooking(LocalTime.of(12, 0), LocalTime.of(13, 0));
        when(bookingRepository.findActiveOverlappingBookings(
                eq(COURT_ID), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        List<TimeSlot> slots = availabilityService.getAvailableSlots(COURT_ID, DATE);

        assertEquals(2, slots.size());
        assertEquals(LocalTime.of(9, 0), slots.getFirst().getStartTime());
        assertEquals(LocalTime.of(12, 0), slots.getFirst().getEndTime());
        assertEquals(LocalTime.of(13, 0), slots.get(1).getStartTime());
        assertEquals(LocalTime.of(17, 0), slots.get(1).getEndTime());
    }

    @Test
    void isAvailableOnlyWhenRequestedIntervalFitsInsideFreeSlot() {
        givenNoBookings();
        LocalDateTime freeStart = DATE.atTime(10, 0);
        LocalDateTime freeEnd = DATE.atTime(11, 0);
        LocalDateTime outsideStart = DATE.atTime(8, 30);
        LocalDateTime outsideEnd = DATE.atTime(9, 30);

        assertTrue(availabilityService.isAvailable(COURT_ID, freeStart, freeEnd));
        assertFalse(availabilityService.isAvailable(COURT_ID, outsideStart, outsideEnd));
    }

    @Test
    void returnsNoSlotsWhenCourtIsNotBookable() {
        Court court = mock(Court.class);
        when(court.isBookable()).thenReturn(false);
        when(courtService.getCourtDetails(COURT_ID)).thenReturn(Optional.of(court));

        assertTrue(availabilityService.getAvailableSlots(COURT_ID, DATE).isEmpty());
        verifyNoInteractions(scheduleService, bookingRepository);
    }

    @Test
    void reportsMissingCourt() {
        when(courtService.getCourtDetails(COURT_ID)).thenReturn(Optional.empty());

        assertThrows(RequestedCourtNotFoundException.class,
                () -> availabilityService.getAvailableSlots(COURT_ID, DATE));
        verifyNoInteractions(scheduleService, bookingRepository);
    }

    private void givenNoBookings() {
        when(bookingRepository.findActiveOverlappingBookings(
                eq(COURT_ID), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());
    }

    private BookingEntity activeBooking(LocalTime start, LocalTime end) {
        BookingEntity booking = mock(BookingEntity.class);
        when(booking.getStartDateTime()).thenReturn(DATE.atTime(start));
        when(booking.getEndDateTime()).thenReturn(DATE.atTime(end));
        return booking;
    }
}
