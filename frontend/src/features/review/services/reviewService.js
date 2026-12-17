import { apiRequest } from '../../../shared/api/apiClient.js'

export function submitReview({ bookingID, rating, comment }) {
  return apiRequest('/api/reviews', {
    method: 'POST',
    body: { bookingID: Number(bookingID), rating: Number(rating), comment },
  })
}

export function replyToReview(reviewID, response) {
  return apiRequest(`/api/reviews/${reviewID}/reply`, {
    method: 'PUT',
    body: { response },
  })
}

export function reportReview(reviewID, { reason, details }) {
  return apiRequest(`/api/reviews/${reviewID}/reports`, {
    method: 'POST',
    body: { reason, details },
  })
}

export function moderateReview(reviewID, approved) {
  return apiRequest(`/api/reviews/${reviewID}/moderation`, {
    method: 'PUT',
    body: { approved },
  })
}

export function resolveReviewReport(reportID, removeReview) {
  return apiRequest(`/api/review-reports/${reportID}/resolution`, {
    method: 'PUT',
    body: { removeReview },
  })
}

export function getFacilityReviews(facilityID) {
  return apiRequest(`/api/facilities/${facilityID}/reviews`)
}
