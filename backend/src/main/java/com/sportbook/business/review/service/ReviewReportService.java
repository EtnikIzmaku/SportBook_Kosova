package com.sportbook.business.review.service;

import com.sportbook.business.review.model.ReviewReport;
import com.sportbook.common.security.User;

public interface ReviewReportService {
    ReviewReport reportReview(User user, int reviewID, String reason, String details);
    void resolveReviewReport(User admin, int reportID, boolean removeReview);
}
