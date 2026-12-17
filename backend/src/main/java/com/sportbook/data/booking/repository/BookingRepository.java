package com.sportbook.data.booking.repository;

import com.sportbook.data.booking.entity.BookingEntity;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<BookingEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from BookingEntity booking where booking.bookingID = :bookingID")
    Optional<BookingEntity> findByIdForUpdate(@Param("bookingID") int bookingID);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select booking from BookingEntity booking
            where booking.status = 'PENDING'
              and booking.createdAt <= :expiredBefore
            order by booking.createdAt
            """)
    List<BookingEntity> findExpiredPendingBookingsForUpdate(
            @Param("expiredBefore") LocalDateTime expiredBefore);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select booking from BookingEntity booking
            where booking.status = 'CONFIRMED'
              and booking.endDateTime <= :endedBefore
            order by booking.endDateTime
            """)
    List<BookingEntity> findEndedConfirmedBookingsForUpdate(
            @Param("endedBefore") LocalDateTime endedBefore);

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

    @Query("""
            SELECT booking
            FROM BookingEntity booking
            WHERE booking.courtID IN (
                SELECT court.courtID
                FROM CourtEntity court
                WHERE court.facility.ownerID = :ownerID
            )
            ORDER BY booking.startDateTime DESC
            """)
    List<BookingEntity> findBookingsForOwner(@Param("ownerID") int ownerID);
}
