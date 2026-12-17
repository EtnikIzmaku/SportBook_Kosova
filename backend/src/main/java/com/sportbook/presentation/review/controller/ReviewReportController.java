package com.sportbook.presentation.review.controller;

import com.sportbook.business.review.service.ReviewReportService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.review.dto.CreateReviewReportRequest;
import com.sportbook.presentation.review.dto.ResolveReviewReportRequest;
import com.sportbook.presentation.review.dto.ReviewReportResponse;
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
public class ReviewReportController {
    private final ReviewReportService reviewReportService;
    private final CurrentUser currentUser;

    public ReviewReportController(ReviewReportService reviewReportService, CurrentUser currentUser) {
        this.reviewReportService = reviewReportService;
        this.currentUser = currentUser;
    }

    @PostMapping("/reviews/{reviewID}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewReportResponse reportReview(@PathVariable int reviewID,
            @Valid @RequestBody CreateReviewReportRequest request) {
        return ReviewReportResponse.from(reviewReportService.reportReview(currentUser.getCurrentUser(), reviewID,
                request.reason(), request.details()));
    }

    @GetMapping("/review-reports/pending")
    public List<ReviewReportResponse> getPendingReports() {
        return reviewReportService.getPendingReports(currentUser.getCurrentUser()).stream()
                .map(ReviewReportResponse::from)
                .toList();
    }

    @PutMapping("/review-reports/{reportID}/resolution")
    public void resolveReviewReport(@PathVariable int reportID,
            @Valid @RequestBody ResolveReviewReportRequest request) {
        reviewReportService.resolveReviewReport(currentUser.getCurrentUser(), reportID, request.removeReview());
    }
}
