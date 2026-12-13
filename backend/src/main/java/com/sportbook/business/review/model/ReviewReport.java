package com.sportbook.business.review.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ReviewReport {

    private final int reportID;
    private final Review review;
    private final int userID;
    private final String reason;
    private final String details;
    private final LocalDateTime createdAt;

    private ReviewReportStatus status;
    private LocalDateTime resolvedAt;

    private ReviewReport(
            int reportID,
            Review review,
            int userID,
            String reason,
            String details,
            ReviewReportStatus status,
            LocalDateTime createdAt,
            LocalDateTime resolvedAt) {

        if (reportID < 0 || userID <= 0) {
            throw new IllegalArgumentException("Report and user IDs are invalid");
        }

        this.review = Objects.requireNonNull(review, "review must not be null");
        if (review.getReviewID() <= 0) {
            throw new IllegalArgumentException("A report must refer to a saved review");
        }

        String cleanReason = Objects.requireNonNull(reason, "reason must not be null").trim();
        if (cleanReason.isBlank()) {
            throw new IllegalArgumentException("Reason must not be blank");
        }

        this.reportID = reportID;
        this.userID = userID;
        this.reason = cleanReason;
        this.details = details == null ? null : details.trim();
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.resolvedAt = resolvedAt;
    }

    public static ReviewReport create(
            Review review,
            int userID,
            String reason,
            String details) {
        return new ReviewReport(
                0,
                review,
                userID,
                reason,
                details,
                ReviewReportStatus.PENDING,
                LocalDateTime.now(),
                null);
    }

    public static ReviewReport restore(
            int reportID,
            Review review,
            int userID,
            String reason,
            String details,
            ReviewReportStatus status,
            LocalDateTime createdAt,
            LocalDateTime resolvedAt) {
        if (reportID <= 0) {
            throw new IllegalArgumentException("Report ID must be positive");
        }

        return new ReviewReport(
                reportID,
                review,
                userID,
                reason,
                details,
                status,
                createdAt,
                resolvedAt);
    }

    public void resolve() {
        if (status != ReviewReportStatus.PENDING) {
            throw new IllegalStateException("Only a pending report can be resolved");
        }

        status = ReviewReportStatus.RESOLVED;
        resolvedAt = LocalDateTime.now();
    }

    public int getReportID() {
        return reportID;
    }

    public Review getReview() {
        return review;
    }

    public int getReviewID() {
        return review.getReviewID();
    }

    public int getUserID() {
        return userID;
    }

    public String getReason() {
        return reason;
    }

    public String getDetails() {
        return details;
    }

    public ReviewReportStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
}