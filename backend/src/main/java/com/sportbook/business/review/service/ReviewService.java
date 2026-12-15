package com.sportbook.business.review.service;

import com.sportbook.business.review.model.Review;
import com.sportbook.business.review.model.ReviewReport;
import com.sportbook.common.security.User;
import java.math.BigDecimal;
import java.util.List;

public interface ReviewService {
    Review create(User player, int bookingID, int rating, String comment);
    List<Review> getApprovedForFacility(int facilityID);
    List<Review> getPending(User admin);
    Review approve(User admin, int reviewID);
    Review remove(User admin, int reviewID);
    Review reply(User owner, int reviewID, String response);
    ReviewReport report(User user, int reviewID, String reason, String details);
    List<ReviewReport> getPendingReports(User admin);
    ReviewReport resolveReport(User admin, int reportID);
    BigDecimal averageRating(int facilityID);
}
