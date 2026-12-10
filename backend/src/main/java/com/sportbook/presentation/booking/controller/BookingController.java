package com.sportbook.presentation.booking.controller;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.business.booking.service.AvailabilityService;
import com.sportbook.business.booking.service.BookingService;
import com.sportbook.common.security.User;
import com.sportbook.presentation.booking.dto.AvailabilityResponse;
import com.sportbook.presentation.booking.dto.BookingRequest;
import com.sportbook.presentation.booking.dto.BookingResponse;
import com.sportbook.presentation.booking.dto.TimeSlotResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
@Validated
public class BookingController {

    private final BookingService bookingService;
    private final AvailabilityService availabilityService;

    public BookingController(BookingService bookingService, AvailabilityService availabilityService) {
        this.bookingService = bookingService;
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public List<BookingResponse> getMyBookings(@AuthenticationPrincipal User user) {
        return bookingService.getBookingsForUser(requireUser(user).userID()).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(
                requireUser(user).userID(),
                request.courtID(),
                request.startDateTime(),
                request.endDateTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(BookingResponse.from(booking));
    }

    @DeleteMapping("/{bookingID}")
    public BookingResponse cancelBooking(
            @AuthenticationPrincipal User user,
            @PathVariable int bookingID) {
        return BookingResponse.from(bookingService.cancelBooking(requireUser(user).userID(), bookingID));
    }

    @GetMapping("/availability")
    public AvailabilityResponse getAvailability(
            @RequestParam int courtID,
            @RequestParam LocalDate date) {
        return new AvailabilityResponse(
                courtID,
                date,
                availabilityService.getAvailableSlots(courtID, date).stream()
                        .map(TimeSlotResponse::from)
                        .toList());
    }

    private User requireUser(User user) {
        if (user == null || user.userID() <= 0) {
            throw new AccessDeniedException("An authenticated user is required");
        }
        return user;
    }
}
