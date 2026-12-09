package com.sportbook.data.booking.repository;

import com.sportbook.data.booking.entity.BookingEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<BookingEntity, Integer> {

    @Query("""
            SELECT booking
            FROM BookingEntity booking
            WHERE booking.courtID = :courtID
              AND booking.status IN ('PENDING', 'CONFIRMED')
              AND booking.startDateTime < :requestedEnd
              AND booking.endDateTime > :requestedStart
            ORDER BY booking.startDateTime
            """)
    List<BookingEntity> findActiveOverlappingBookings(
            @Param("courtID") int courtID,
            @Param("requestedStart") LocalDateTime requestedStart,
            @Param("requestedEnd") LocalDateTime requestedEnd);

    @Query("""
            SELECT booking
            FROM BookingEntity booking
            WHERE booking.userID = :userID
            ORDER BY booking.createdAt DESC
            """)
    List<BookingEntity> findBookingsForUser(@Param("userID") int userID);
}
