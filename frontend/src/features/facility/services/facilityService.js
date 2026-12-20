import { apiRequest } from '../../../shared/api/apiClient.js'

export function getMyFacilities() {
  return apiRequest('/api/facilities/mine')
}

export function saveFacility(facilityID, facility) {
  return facilityID
    ? apiRequest(`/api/facilities/${facilityID}`, { method: 'PUT', body: facility })
    : apiRequest('/api/facilities', { method: 'POST', body: facility })
}

export function getFacilities(status) {
  return apiRequest(`/api/facilities?status=${status}`)
}

export function getPendingFacilities() {
  return getFacilities('PENDING')
}

export function deactivateFacility(facilityID) {
  return apiRequest(`/api/facilities/${facilityID}/status`, { method: 'PUT', body: { status: 'INACTIVE' } })
}

export function reviewFacility(facilityID, approved) {
  return apiRequest(`/api/facilities/${facilityID}/review`, { method: 'PUT', body: { approved } })
}
