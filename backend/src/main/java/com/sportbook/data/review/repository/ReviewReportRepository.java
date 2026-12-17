package com.sportbook.data.review.repository;

import com.sportbook.data.review.entity.ReviewReportEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ReviewReportRepository extends Repository<ReviewReportEntity, Integer> {

    Optional<ReviewReportEntity> findById(int reportID);

    @Query("""
            SELECT report
            FROM ReviewReportEntity report
            JOIN FETCH report.review
            WHERE report.status = :status
            ORDER BY report.createdAt ASC
            """)
    List<ReviewReportEntity> findByStatusWithReviewOrderByCreatedAtAsc(@Param("status") String status);

    ReviewReportEntity save(ReviewReportEntity entity);
}
