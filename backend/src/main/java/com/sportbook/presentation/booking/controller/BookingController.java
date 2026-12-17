package com.sportbook.presentation.booking.controller;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.business.booking.service.AvailabilityService;
import com.sportbook.business.booking.service.BookingService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.booking.dto.AvailabilityResponse;
import com.sportbook.presentation.booking.dto.BookingRequest;
import com.sportbook.presentation.booking.dto.BookingResponse;
import com.sportbook.presentation.booking.dto.CancelBookingRequest;
import com.sportbook.presentation.booking.dto.TimeSlotResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@Validated
public class BookingController {

    private final BookingService bookingService;
    private final AvailabilityService availabilityService;
    private final CurrentUser currentUser;

    public BookingController(
            BookingService bookingService,
            AvailabilityService availabilityService,
            CurrentUser currentUser) {
        this.bookingService = bookingService;
        this.availabilityService = availabilityService;
        this.currentUser = currentUser;
    }

    @GetMapping({"", "/me"})
    public List<BookingResponse> getMyBookings() {
        return bookingService.getBookingsForUser(currentUser.getCurrentUser().userID()).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @GetMapping("/owner")
    public List<BookingResponse> getBookingsForOwner() {
        return bookingService.getBookingsForOwner(currentUser.getCurrentUser()).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @GetMapping("/{bookingID}")
    public BookingResponse getBooking(@PathVariable int bookingID) {
        return BookingResponse.from(bookingService.getBooking(currentUser.getCurrentUser(), bookingID));
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(
                currentUser.getCurrentUser().userID(),
                request.courtID(),
                request.startDateTime(),
                request.endDateTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(BookingResponse.from(booking));
    }

    @DeleteMapping("/{bookingID}")
    public BookingResponse cancelBooking(@PathVariable int bookingID) {
        return BookingResponse.from(
                bookingService.cancelBooking(currentUser.getCurrentUser().userID(), bookingID));
    }

    @PostMapping("/{bookingID}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable int bookingID,
            @Valid @RequestBody CancelBookingRequest request) {
        return BookingResponse.from(bookingService.cancelBooking(
                currentUser.getCurrentUser().userID(), bookingID, request.reason()));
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
}
