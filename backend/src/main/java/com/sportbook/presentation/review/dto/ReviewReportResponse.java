package com.sportbook.presentation.review.dto;

import com.sportbook.business.review.model.ReviewReport;
import java.time.LocalDateTime;

public record ReviewReportResponse(
        int reportID, int reviewID, int userID, String reason, String details,
        String status, LocalDateTime createdAt, LocalDateTime resolvedAt) {

    public static ReviewReportResponse from(ReviewReport report) {
        return new ReviewReportResponse(report.getReportID(), report.getReviewID(), report.getUserID(),
                report.getReason(), report.getDetails(), report.getStatus().name(), report.getCreatedAt(),
                report.getResolvedAt());
    }
}
