package com.sportbook.business.review.service;

import com.sportbook.business.facility.service.FacilityService;
import com.sportbook.business.review.model.Review;
import com.sportbook.business.review.model.ReviewReport;
import com.sportbook.common.security.User;
import com.sportbook.data.review.entity.ReviewEntity;
import com.sportbook.data.review.entity.ReviewReportEntity;
import com.sportbook.data.review.mapper.ReviewMapper;
import com.sportbook.data.review.mapper.ReviewReportMapper;
import com.sportbook.data.review.repository.ReviewReportRepository;
import com.sportbook.data.review.repository.ReviewRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewReportServiceImpl implements ReviewReportService {
    private final ReviewReportRepository reports;
    private final ReviewReportMapper reportMapper;
    private final ReviewRepository reviews;
    private final ReviewMapper reviewMapper;
    private final FacilityService facilityService;

    public ReviewReportServiceImpl(ReviewReportRepository reports, ReviewReportMapper reportMapper,
            ReviewRepository reviews, ReviewMapper reviewMapper, FacilityService facilityService) {
        this.reports = reports;
        this.reportMapper = reportMapper;
        this.reviews = reviews;
        this.reviewMapper = reviewMapper;
        this.facilityService = facilityService;
    }

    @Override @Transactional
    public ReviewReport reportReview(User user, int reviewID, String reason, String details) {
        Review review = reviews.findById(reviewID).map(reviewMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + reviewID));
        if (!review.isApproved()) throw new IllegalStateException("Only an approved review can be reported");
        ReviewReport report = ReviewReport.create(review, user.userID(), reason, details);
        ReviewEntity reviewEntity = reviews.findById(reviewID).orElseThrow();
        return reportMapper.toModel(reports.save(reportMapper.toEntity(report, reviewEntity)));
    }

    @Override @Transactional
    public void resolveReviewReport(User admin, int reportID, boolean removeReview) {
        requireAdmin(admin);
        ReviewReportEntity entity = reports.findById(reportID)
                .orElseThrow(() -> new IllegalArgumentException("Review report not found: " + reportID));
        ReviewReport report = reportMapper.toModel(entity);
        int facilityID = report.getReview().getFacilityID();
        if (removeReview) {
            Review review = report.getReview();
            review.remove();
            reviews.save(reviewMapper.toEntity(review));
        }
        report.resolve();
        reports.save(reportMapper.toEntity(report, entity.getReview()));
        if (removeReview) facilityService.updateAverageRating(facilityID, reviews.averageRating(facilityID));
    }

    @Override @Transactional(readOnly = true)
    public List<ReviewReport> getPendingReports(User admin) {
        requireAdmin(admin);
        return reports.findByStatusWithReviewOrderByCreatedAtAsc("PENDING").stream()
                .map(reportMapper::toModel)
                .toList();
    }

    private void requireAdmin(User admin) {
        if (admin == null || !admin.hasRole(User.ADMIN)) {
            throw new AccessDeniedException("Only an administrator can resolve review reports");
        }
    }
}
