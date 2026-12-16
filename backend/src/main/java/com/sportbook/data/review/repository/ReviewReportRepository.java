package com.sportbook.data.review.repository;

import com.sportbook.data.review.entity.ReviewReportEntity;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface ReviewReportRepository extends Repository<ReviewReportEntity, Integer> {

    Optional<ReviewReportEntity> findById(int reportID);

    ReviewReportEntity save(ReviewReportEntity entity);
}
