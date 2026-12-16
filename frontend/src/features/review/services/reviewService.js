import { apiRequest } from '../../../shared/api/apiClient.js'

export function getFacilityReviews(facilityID) {
  return apiRequest(`/api/facilities/${facilityID}/reviews`)
}
