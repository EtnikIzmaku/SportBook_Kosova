package com.sportbook.repository;

import com.sportbook.domain.Booking;
import com.sportbook.domain.BookingStatus;
import com.sportbook.repository.BookingEntity;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public Booking toModel(BookingEntity entity) {
        return Booking.restore(
                entity.getBookingID(),
                entity.getUserID(),
                entity.getCourtID(),
                entity.getStartDateTime(),
                entity.getEndDateTime(),
                BookingStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getCancellationReason());
    }

    public BookingEntity toEntity(Booking booking) {
        BookingEntity entity = new BookingEntity();
        entity.setBookingID(booking.getBookingID());
        entity.setUserID(booking.getUserID());
        entity.setCourtID(booking.getCourtID());
        entity.setStartDateTime(booking.getStartDateTime());
        entity.setEndDateTime(booking.getEndDateTime());
        entity.setStatus(booking.getStatus().name());
        entity.setCreatedAt(booking.getCreatedAt());
        entity.setCancellationReason(booking.getCancellationReason());
        return entity;
    }
}
