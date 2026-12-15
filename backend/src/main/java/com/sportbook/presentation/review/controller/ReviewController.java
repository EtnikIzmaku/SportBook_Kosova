package com.sportbook.presentation.review.controller;

import com.sportbook.business.review.service.ReviewService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final CurrentUser currentUser;

    public ReviewController(ReviewService reviewService, CurrentUser currentUser) {
        this.reviewService = reviewService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@Valid @RequestBody CreateReviewRequest request) {
        return ReviewResponse.from(reviewService.create(currentUser.getCurrentUser(), request.bookingID(),
                request.rating(), request.comment()));
    }

    @GetMapping("/facilities/{facilityID}")
    public List<ReviewResponse> getForFacility(@PathVariable int facilityID) {
        return reviewService.getApprovedForFacility(facilityID).stream().map(ReviewResponse::from).toList();
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewReportResponse report(@Valid @RequestBody CreateReviewReportRequest request) {
        return ReviewReportResponse.from(reviewService.report(currentUser.getCurrentUser(), request.reviewID(),
                request.reason(), request.details()));
    }

    @PutMapping("/{reviewID}/reply")
    public ReviewResponse reply(@PathVariable int reviewID, @Valid @RequestBody OwnerReplyRequest request) {
        return ReviewResponse.from(reviewService.reply(currentUser.getCurrentUser(), reviewID, request.response()));
    }

    @GetMapping("/moderation/pending")
    public List<ReviewResponse> getPendingReviews() {
        return reviewService.getPending(currentUser.getCurrentUser()).stream().map(ReviewResponse::from).toList();
    }

    @PutMapping("/{reviewID}/approve")
    public ReviewResponse approve(@PathVariable int reviewID) {
        return ReviewResponse.from(reviewService.approve(currentUser.getCurrentUser(), reviewID));
    }

    @PutMapping("/{reviewID}/remove")
    public ReviewResponse remove(@PathVariable int reviewID) {
        return ReviewResponse.from(reviewService.remove(currentUser.getCurrentUser(), reviewID));
    }

    @GetMapping("/moderation/reports")
    public List<ReviewReportResponse> getPendingReports() {
        return reviewService.getPendingReports(currentUser.getCurrentUser()).stream()
                .map(ReviewReportResponse::from).toList();
    }

    @PutMapping("/reports/{reportID}/resolve")
    public ReviewReportResponse resolveReport(@PathVariable int reportID) {
        return ReviewReportResponse.from(reviewService.resolveReport(currentUser.getCurrentUser(), reportID));
    }
}
