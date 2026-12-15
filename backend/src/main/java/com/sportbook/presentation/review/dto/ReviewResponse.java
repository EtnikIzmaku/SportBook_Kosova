package com.sportbook.presentation.review.dto;

import com.sportbook.business.review.model.Review;
import java.time.LocalDateTime;

public record ReviewResponse(
        int reviewID,
        int bookingID,
        int facilityID,
        int rating,
        String comment,
        LocalDateTime createdAt,
        String status,
        String ownerResponse,
        LocalDateTime ownerResponseAt) {

    public static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getReviewID(), review.getBookingID(), review.getFacilityID(),
                review.getRating(), review.getComment(), review.getCreatedAt(), review.getStatus().name(),
                review.getOwnerResponse(), review.getOwnerResponseAt());
    }
}
