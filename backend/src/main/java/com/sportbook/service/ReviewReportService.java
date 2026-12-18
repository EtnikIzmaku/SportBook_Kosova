package com.sportbook.service;

import com.sportbook.domain.ReviewReport;
import com.sportbook.common.security.User;
import java.util.List;

public interface ReviewReportService {
    ReviewReport reportReview(User user, int reviewID, String reason, String details);
    void resolveReviewReport(User admin, int reportID, boolean removeReview);
    List<ReviewReport> getPendingReports(User admin);
}
