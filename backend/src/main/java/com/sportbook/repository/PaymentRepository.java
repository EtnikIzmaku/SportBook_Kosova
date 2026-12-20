package com.sportbook.repository;

import com.sportbook.repository.PaymentEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT payment FROM PaymentEntity payment WHERE payment.paymentID = :paymentID")
    Optional<PaymentEntity> findByIdForUpdate(@Param("paymentID") int paymentID);

    boolean existsByBookingIDAndStatus(int bookingID, String status);

    List<PaymentEntity> findByBookingIDOrderByCreatedAtDesc(int bookingID);

    List<PaymentEntity> findByBookingIDInOrderByCreatedAtDesc(Collection<Integer> bookingIDs);
}
