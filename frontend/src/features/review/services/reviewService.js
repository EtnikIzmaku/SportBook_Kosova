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

export function getFacilityReviews(facilityID) {
  return apiRequest(`/api/facilities/${facilityID}/reviews`)
}
