package com.sportbook.business.review.service;

import com.sportbook.business.facility.service.FacilityService;
import com.sportbook.business.review.model.Review;
import com.sportbook.business.review.model.ReviewReport;
import com.sportbook.common.security.User;
import com.sportbook.data.booking.entity.BookingEntity;
import com.sportbook.data.booking.repository.BookingRepository;
import com.sportbook.data.facility.entity.CourtEntity;
import com.sportbook.data.facility.repository.CourtRepository;
import com.sportbook.data.facility.repository.FacilityRepository;
import com.sportbook.data.review.entity.ReviewEntity;
import com.sportbook.data.review.entity.ReviewReportEntity;
import com.sportbook.data.review.mapper.ReviewMapper;
import com.sportbook.data.review.mapper.ReviewReportMapper;
import com.sportbook.data.review.repository.ReviewReportRepository;
import com.sportbook.data.review.repository.ReviewRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviews;
    private final ReviewReportRepository reports;
    private final BookingRepository bookings;
    private final CourtRepository courts;
    private final FacilityRepository facilities;
    private final ReviewMapper reviewMapper;
    private final ReviewReportMapper reportMapper;
    private final FacilityService facilityService;

    public ReviewServiceImpl(ReviewRepository reviews, ReviewReportRepository reports,
            BookingRepository bookings, CourtRepository courts, FacilityRepository facilities,
            ReviewMapper reviewMapper, ReviewReportMapper reportMapper, FacilityService facilityService) {
        this.reviews = reviews;
        this.reports = reports;
        this.bookings = bookings;
        this.courts = courts;
        this.facilities = facilities;
        this.reviewMapper = reviewMapper;
        this.reportMapper = reportMapper;
        this.facilityService = facilityService;
    }

    @Override @Transactional
    public Review create(User player, int bookingID, int rating, String comment) {
        requireRole(player, User.PLAYER);
        BookingEntity booking = bookings.findById(bookingID)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingID));
        if (booking.getUserID() != player.userID()) throw new AccessDeniedException("This booking belongs to another user");
        if (!"COMPLETED".equals(booking.getStatus())) throw new IllegalStateException("Only completed bookings can be reviewed");
        if (reviews.existsByBookingID(bookingID)) throw new IllegalStateException("This booking already has a review");
        CourtEntity court = courts.findById(booking.getCourtID())
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + booking.getCourtID()));
        Review saved = reviewMapper.toModel(reviews.save(reviewMapper.toEntity(
                Review.create(bookingID, court.getFacility().getFacilityID(), rating, comment))));
        return saved;
    }

    @Override @Transactional(readOnly = true)
    public List<Review> getApprovedForFacility(int facilityID) {
        return reviews.findByFacilityIDAndStatus(facilityID, "APPROVED").stream().map(reviewMapper::toModel).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<Review> getPending(User admin) {
        requireRole(admin, User.ADMIN);
        return reviews.findByStatus("PENDING").stream().map(reviewMapper::toModel).toList();
    }

    @Override @Transactional
    public Review approve(User admin, int reviewID) {
        requireRole(admin, User.ADMIN);
        Review review = findReview(reviewID);
        review.approve();
        Review saved = save(review);
        syncAverage(saved.getFacilityID());
        return saved;
    }

    @Override @Transactional
    public Review remove(User admin, int reviewID) {
        requireRole(admin, User.ADMIN);
        Review review = findReview(reviewID);
        int facilityID = review.getFacilityID();
        review.remove();
        Review saved = save(review);
        syncAverage(facilityID);
        return saved;
    }

    @Override @Transactional
    public Review reply(User owner, int reviewID, String response) {
        requireRole(owner, User.OWNER);
        Review review = findReview(reviewID);
        int facilityOwner = facilities.findById(review.getFacilityID())
                .orElseThrow(() -> new IllegalArgumentException("Facility not found: " + review.getFacilityID())).getOwnerID();
        if (facilityOwner != owner.userID()) throw new AccessDeniedException("Only the facility owner can reply");
        review.reply(response);
        return save(review);
    }

    @Override @Transactional
    public ReviewReport report(User user, int reviewID, String reason, String details) {
        Review review = findReview(reviewID);
        if (!review.isApproved()) throw new IllegalStateException("Only an approved review can be reported");
        ReviewReport report = ReviewReport.create(review, user.userID(), reason, details);
        ReviewEntity reviewEntity = reviews.findById(reviewID).orElseThrow();
        return reportMapper.toModel(reports.save(reportMapper.toEntity(report, reviewEntity)));
    }

    @Override @Transactional(readOnly = true)
    public List<ReviewReport> getPendingReports(User admin) {
        requireRole(admin, User.ADMIN);
        return reports.findByStatus("PENDING").stream().map(reportMapper::toModel).toList();
    }

    @Override @Transactional
    public ReviewReport resolveReport(User admin, int reportID) {
        requireRole(admin, User.ADMIN);
        ReviewReportEntity entity = reports.findById(reportID)
                .orElseThrow(() -> new IllegalArgumentException("Review report not found: " + reportID));
        ReviewReport report = reportMapper.toModel(entity);
        report.resolve();
        return reportMapper.toModel(reports.save(reportMapper.toEntity(report, entity.getReview())));
    }

    @Override @Transactional(readOnly = true)
    public BigDecimal averageRating(int facilityID) {
        return reviews.averageRating(facilityID);
    }

    private Review findReview(int id) {
        return reviews.findById(id).map(reviewMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + id));
    }

    private Review save(Review review) {
        return reviewMapper.toModel(reviews.save(reviewMapper.toEntity(review)));
    }

    private void syncAverage(int facilityID) {
        BigDecimal average = reviews.averageRating(facilityID);
        if (average != null) facilityService.updateAverageRating(facilityID, average);
    }

    private void requireRole(User user, String role) {
        if (user == null || !user.hasRole(role)) throw new AccessDeniedException("Role required: " + role);
    }
}
