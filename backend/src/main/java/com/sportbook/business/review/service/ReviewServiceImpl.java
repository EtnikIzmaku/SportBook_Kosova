package com.sportbook.business.review.service;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.business.booking.service.BookingService;
import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.service.CourtService;
import com.sportbook.business.facility.service.FacilityService;
import com.sportbook.business.review.model.Review;
import com.sportbook.common.security.User;
import com.sportbook.data.review.mapper.ReviewMapper;
import com.sportbook.data.review.repository.ReviewRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviews;
    private final BookingService bookingService;
    private final CourtService courtService;
    private final ReviewMapper reviewMapper;
    private final FacilityService facilityService;

    public ReviewServiceImpl(ReviewRepository reviews, BookingService bookingService, CourtService courtService,
            ReviewMapper reviewMapper, FacilityService facilityService) {
        this.reviews = reviews;
        this.bookingService = bookingService;
        this.courtService = courtService;
        this.reviewMapper = reviewMapper;
        this.facilityService = facilityService;
    }

    @Override @Transactional
    public Review submitReview(User client, int bookingID, int rating, String comment) {
        requireRole(client, User.PLAYER);
        Booking booking = bookingService.getBooking(client, bookingID);
        if (booking.getUserID() != client.userID()) throw new AccessDeniedException("This booking belongs to another user");
        if (!bookingService.isBookingCompleted(bookingID)) throw new IllegalStateException("Only completed bookings can be reviewed");
        if (reviews.existsByBookingID(bookingID)) throw new IllegalStateException("This booking already has a review");
        Court court = courtService.getCourtDetails(booking.getCourtID())
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + booking.getCourtID()));
        Review saved = reviewMapper.toModel(reviews.save(reviewMapper.toEntity(
                Review.create(bookingID, court.getFacility().getFacilityID(), rating, comment))));
        return saved;
    }

    @Override @Transactional(readOnly = true)
    public List<Review> getFacilityReviews(int facilityID) {
        return reviews.findByFacilityIDAndStatus(facilityID, "APPROVED").stream().map(reviewMapper::toModel).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<Review> getPendingReviews(User admin) {
        requireRole(admin, User.ADMIN);
        return reviews.findByStatusOrderByCreatedAtAsc("PENDING").stream()
                .map(reviewMapper::toModel)
                .toList();
    }

    @Override @Transactional
    public void moderateReview(User admin, int reviewID, boolean approved) {
        requireRole(admin, User.ADMIN);
        Review review = findReview(reviewID);
        if (approved) {
            review.approve();
        } else {
            review.remove();
        }
        save(review);
        syncAverage(review.getFacilityID());
    }

    @Override @Transactional
    public void replyToReview(User owner, int reviewID, String response) {
        requireRole(owner, User.OWNER);
        Review review = findReview(reviewID);
        Booking booking = bookingService.getBooking(owner, review.getBookingID());
        boolean isFacilityOwner = courtService.getCourtDetails(booking.getCourtID())
                .map(Court::getFacility)
                .map(facility -> facility.isOwnedBy(owner.userID()))
                .orElse(false);
        if (!isFacilityOwner) throw new AccessDeniedException("Only the facility owner can reply");
        review.reply(response);
        save(review);
    }

    private Review findReview(int id) {
        return reviews.findById(id).map(reviewMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + id));
    }

    private Review save(Review review) {
        return reviewMapper.toModel(reviews.save(reviewMapper.toEntity(review)));
    }

    private void syncAverage(int facilityID) {
        facilityService.updateAverageRating(facilityID, reviews.averageRating(facilityID));
    }

    private void requireRole(User user, String role) {
        if (user == null || !user.hasRole(role)) throw new AccessDeniedException("Role required: " + role);
    }
}
