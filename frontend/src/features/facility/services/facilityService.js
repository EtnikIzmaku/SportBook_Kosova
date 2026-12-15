import { apiRequest } from '../../../shared/api/apiClient.js'

export function getMyFacilities() {
  return apiRequest('/api/facilities/mine')
}

export function saveFacility(facilityID, facility) {
  return facilityID
    ? apiRequest(`/api/facilities/${facilityID}`, { method: 'PUT', body: facility })
    : apiRequest('/api/facilities', { method: 'POST', body: facility })
}
