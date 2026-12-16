package com.sportbook.presentation.review.controller;

import com.sportbook.business.review.service.ReviewService;
import com.sportbook.business.review.service.ReviewReportService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.review.dto.CreateReviewReportRequest;
import com.sportbook.presentation.review.dto.CreateReviewRequest;
import com.sportbook.presentation.review.dto.OwnerReplyRequest;
import com.sportbook.presentation.review.dto.ReviewReportResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final ReviewReportService reviewReportService;
    private final CurrentUser currentUser;

    public ReviewController(ReviewService reviewService, ReviewReportService reviewReportService, CurrentUser currentUser) {
        this.reviewService = reviewService;
        this.reviewReportService = reviewReportService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@Valid @RequestBody CreateReviewRequest request) {
        return ReviewResponse.from(reviewService.submitReview(currentUser.getCurrentUser(), request.bookingID(),
                request.rating(), request.comment()));
    }

    @GetMapping("/facilities/{facilityID}")
    public List<ReviewResponse> getForFacility(@PathVariable int facilityID) {
        return reviewService.getFacilityReviews(facilityID).stream().map(ReviewResponse::from).toList();
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewReportResponse report(@Valid @RequestBody CreateReviewReportRequest request) {
        return ReviewReportResponse.from(reviewReportService.reportReview(currentUser.getCurrentUser(), request.reviewID(),
                request.reason(), request.details()));
    }

    @PutMapping("/{reviewID}/reply")
    public void reply(@PathVariable int reviewID, @Valid @RequestBody OwnerReplyRequest request) {
        reviewService.replyToReview(currentUser.getCurrentUser(), reviewID, request.response());
    }

    @PutMapping("/{reviewID}/approve")
    public void approve(@PathVariable int reviewID) {
        reviewService.moderateReview(currentUser.getCurrentUser(), reviewID, true);
    }

    @PutMapping("/{reviewID}/remove")
    public void remove(@PathVariable int reviewID) {
        reviewService.moderateReview(currentUser.getCurrentUser(), reviewID, false);
    }

    @PutMapping("/reports/{reportID}/resolve")
    public void resolveReport(@PathVariable int reportID,
            @RequestParam(defaultValue = "false") boolean removeReview) {
        reviewReportService.resolveReviewReport(currentUser.getCurrentUser(), reportID, removeReview);
    }
}
