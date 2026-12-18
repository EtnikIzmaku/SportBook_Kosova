package com.sportbook.repository;

import com.sportbook.domain.Review;
import com.sportbook.domain.ReviewStatus;
import com.sportbook.repository.ReviewEntity;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public Review toModel(ReviewEntity entity) {
        return Review.restore(
                entity.getReviewID(),
                entity.getBookingID(),
                entity.getFacilityID(),
                entity.getRating(),
                entity.getComment(),
                entity.getCreatedAt(),
                ReviewStatus.valueOf(entity.getStatus()),
                entity.getOwnerResponse(),
                entity.getOwnerResponseAt());
    }

    public ReviewEntity toEntity(Review review) {
        ReviewEntity entity = new ReviewEntity();
        entity.setReviewID(review.getReviewID());
        entity.setBookingID(review.getBookingID());
        entity.setFacilityID(review.getFacilityID());
        entity.setRating(review.getRating());
        entity.setComment(review.getComment());
        entity.setCreatedAt(review.getCreatedAt());
        entity.setStatus(review.getStatus().name());
        entity.setOwnerResponse(review.getOwnerResponse());
        entity.setOwnerResponseAt(review.getOwnerResponseAt());
        return entity;
    }
}
