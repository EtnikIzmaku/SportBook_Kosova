import { apiRequest } from '../../../shared/api/apiClient.js'

export function getMyFacilities() {
  return apiRequest('/api/facilities/mine')
}

export function saveFacility(facilityID, facility) {
  return facilityID
    ? apiRequest(`/api/facilities/${facilityID}`, { method: 'PUT', body: facility })
    : apiRequest('/api/facilities', { method: 'POST', body: facility })
}

export function getPendingFacilities() {
  return apiRequest('/api/facilities?status=PENDING')
}

export function reviewFacility(facilityID, approved) {
  return apiRequest(`/api/facilities/${facilityID}/review`, { method: 'PUT', body: { approved } })
}
