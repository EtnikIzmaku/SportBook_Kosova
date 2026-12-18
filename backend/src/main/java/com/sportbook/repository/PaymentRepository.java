package com.sportbook.repository;

import com.sportbook.repository.PaymentEntity;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Integer> {

    boolean existsByBookingIDAndStatus(int bookingID, String status);

    List<PaymentEntity> findByBookingIDOrderByCreatedAtDesc(int bookingID);

    List<PaymentEntity> findByBookingIDInOrderByCreatedAtDesc(Collection<Integer> bookingIDs);
}
