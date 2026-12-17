package com.sportbook.business.review.service;

import com.sportbook.business.review.model.Review;
import com.sportbook.common.security.User;
import java.util.List;

public interface ReviewService {
    Review submitReview(User client, int bookingID, int rating, String comment);
    void moderateReview(User admin, int reviewID, boolean approved);
    void replyToReview(User owner, int reviewID, String response);
    List<Review> getFacilityReviews(int facilityID);
    List<Review> getPendingReviews(User admin);
}
