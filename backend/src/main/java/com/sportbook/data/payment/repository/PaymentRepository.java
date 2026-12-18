package com.sportbook.data.payment.repository;

import com.sportbook.data.payment.entity.PaymentEntity;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Integer> {

    boolean existsByBookingIDAndStatus(int bookingID, String status);

    List<PaymentEntity> findByBookingIDOrderByCreatedAtDesc(int bookingID);

    List<PaymentEntity> findByBookingIDInOrderByCreatedAtDesc(Collection<Integer> bookingIDs);
}
