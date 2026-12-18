package com.sportbook.repository;

import com.sportbook.domain.ReviewReport;
import com.sportbook.domain.ReviewReportStatus;
import com.sportbook.repository.ReviewEntity;
import com.sportbook.repository.ReviewReportEntity;
import org.springframework.stereotype.Component;

@Component
public class ReviewReportMapper {

    private final ReviewMapper reviewMapper;

    public ReviewReportMapper(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    public ReviewReport toModel(ReviewReportEntity entity) {
        return ReviewReport.restore(
                entity.getReportID(),
                reviewMapper.toModel(entity.getReview()),
                entity.getUserID(),
                entity.getReason(),
                entity.getDetails(),
                ReviewReportStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getResolvedAt());
    }

    public ReviewReportEntity toEntity(ReviewReport report) {
        return toEntity(report, reviewMapper.toEntity(report.getReview()));
    }

    public ReviewReportEntity toEntity(ReviewReport report, ReviewEntity reviewEntity) {
        ReviewReportEntity entity = new ReviewReportEntity();
        entity.setReportID(report.getReportID());
        entity.setReview(reviewEntity);
        entity.setUserID(report.getUserID());
        entity.setReason(report.getReason());
        entity.setDetails(report.getDetails());
        entity.setStatus(report.getStatus().name());
        entity.setCreatedAt(report.getCreatedAt());
        entity.setResolvedAt(report.getResolvedAt());
        return entity;
    }
}
