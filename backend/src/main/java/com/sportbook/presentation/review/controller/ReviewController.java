package com.sportbook.presentation.review.controller;

import com.sportbook.business.review.service.ReviewService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.review.dto.CreateReviewRequest;
import com.sportbook.presentation.review.dto.ModerationRequest;
import com.sportbook.presentation.review.dto.OwnerReplyRequest;
import com.sportbook.presentation.review.dto.ReviewResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReviewController {
    private final ReviewService reviewService;
    private final CurrentUser currentUser;

    public ReviewController(ReviewService reviewService, CurrentUser currentUser) {
        this.reviewService = reviewService;
        this.currentUser = currentUser;
    }

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse submitReview(@Valid @RequestBody CreateReviewRequest request) {
        return ReviewResponse.from(reviewService.submitReview(currentUser.getCurrentUser(), request.bookingID(),
                request.rating(), request.comment()));
    }

    @PutMapping("/reviews/{reviewID}/moderation")
    public void moderateReview(@PathVariable int reviewID, @Valid @RequestBody ModerationRequest request) {
        reviewService.moderateReview(currentUser.getCurrentUser(), reviewID, request.approved());
    }

    @PutMapping("/reviews/{reviewID}/reply")
    public void replyToReview(@PathVariable int reviewID, @Valid @RequestBody OwnerReplyRequest request) {
        reviewService.replyToReview(currentUser.getCurrentUser(), reviewID, request.response());
    }

    @GetMapping("/reviews/pending")
    public List<ReviewResponse> getPendingReviews() {
        return reviewService.getPendingReviews(currentUser.getCurrentUser()).stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @GetMapping("/facilities/{facilityID}/reviews")
    public List<ReviewResponse> getFacilityReviews(@PathVariable int facilityID) {
        return reviewService.getFacilityReviews(facilityID).stream().map(ReviewResponse::from).toList();
    }
}
