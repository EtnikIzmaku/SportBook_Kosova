package com.sportbook.data.review.mapper;

import com.sportbook.business.review.model.ReviewReport;
import com.sportbook.business.review.model.ReviewReportStatus;
import com.sportbook.data.review.entity.ReviewEntity;
import com.sportbook.data.review.entity.ReviewReportEntity;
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
