package com.sportbook.data.review.repository;

import com.sportbook.data.review.entity.ReviewReportEntity;
import java.util.Optional;
import java.util.List;
import org.springframework.data.repository.Repository;

public interface ReviewReportRepository extends Repository<ReviewReportEntity, Integer> {

    Optional<ReviewReportEntity> findById(int reportID);

    List<ReviewReportEntity> findByStatus(String status);

    ReviewReportEntity save(ReviewReportEntity entity);
}
