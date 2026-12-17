package com.sportbook.data.review.repository;

import com.sportbook.data.review.entity.ReviewEntity;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends Repository<ReviewEntity, Integer> {

    Optional<ReviewEntity> findById(int reviewID);

    boolean existsByBookingID(int bookingID);

    List<ReviewEntity> findByFacilityIDAndStatus(int facilityID, String status);

    List<ReviewEntity> findByStatusOrderByCreatedAtAsc(String status);

    @Query(value = """
            SELECT CAST(AVG(r.rating) AS DECIMAL(3, 2))
            FROM reviews r
            WHERE r.facility_id = :facilityID
              AND r.status = 'APPROVED'
            """, nativeQuery = true)
    BigDecimal averageRating(@Param("facilityID") int facilityID);

    ReviewEntity save(ReviewEntity entity);
}
