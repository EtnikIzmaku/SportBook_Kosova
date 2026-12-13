package com.sportbook.business.review.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review {

    private final int reviewID;
    private final int bookingID;
    private final int facilityID;
    private final int rating;
    private final String comment;
    private final LocalDateTime createdAt;

    private ReviewStatus status;
    private String ownerResponse;
    private LocalDateTime ownerResponseAt;

    private Review(
            int reviewID,
            int bookingID,
            int facilityID,
            int rating,
            String comment,
            LocalDateTime createdAt,
            ReviewStatus status,
            String ownerResponse,
            LocalDateTime ownerResponseAt) {

        if (reviewID < 0 || bookingID <= 0 || facilityID <= 0) {
            throw new IllegalArgumentException("Review and related IDs are invalid");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        this.reviewID = reviewID;
        this.bookingID = bookingID;
        this.facilityID = facilityID;
        this.rating = rating;
        this.comment = normalizeComment(comment);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.ownerResponse = ownerResponse;
        this.ownerResponseAt = ownerResponseAt;
    }

    public static Review create(
            int bookingID,
            int facilityID,
            int rating,
            String comment) {
        return new Review(
                0,
                bookingID,
                facilityID,
                rating,
                comment,
                LocalDateTime.now(),
                ReviewStatus.PENDING,
                null,
                null);
    }

    public static Review restore(
            int reviewID,
            int bookingID,
            int facilityID,
            int rating,
            String comment,
            LocalDateTime createdAt,
            ReviewStatus status,
            String ownerResponse,
            LocalDateTime ownerResponseAt) {
        if (reviewID <= 0) {
            throw new IllegalArgumentException("Review ID must be positive");
        }

        return new Review(
                reviewID,
                bookingID,
                facilityID,
                rating,
                comment,
                createdAt,
                status,
                ownerResponse,
                ownerResponseAt);
    }

    public void approve() {
        if (status != ReviewStatus.PENDING) {
            throw new IllegalStateException("Only a pending review can be approved");
        }
        status = ReviewStatus.APPROVED;
    }

    public void remove() {
        if (status == ReviewStatus.REMOVED) {
            throw new IllegalStateException("Review is already removed");
        }
        status = ReviewStatus.REMOVED;
    }

    public void reply(String response) {
        if (status != ReviewStatus.APPROVED) {
            throw new IllegalStateException("Only an approved review can receive a reply");
        }

        String cleanResponse = Objects.requireNonNull(response, "response must not be null").trim();
        if (cleanResponse.isBlank()) {
            throw new IllegalArgumentException("Response must not be blank");
        }

        ownerResponse = cleanResponse;
        ownerResponseAt = LocalDateTime.now();
    }

    public boolean isApproved() {
        return status == ReviewStatus.APPROVED;
    }

    public int getReviewID() {
        return reviewID;
    }

    public int getBookingID() {
        return bookingID;
    }

    public int getFacilityID() {
        return facilityID;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public String getOwnerResponse() {
        return ownerResponse;
    }

    public LocalDateTime getOwnerResponseAt() {
        return ownerResponseAt;
    }

    private static String normalizeComment(String comment) {
        if (comment == null) {
            return null;
        }

        String cleanComment = comment.trim();
        return cleanComment.isEmpty() ? null : cleanComment;
    }
}