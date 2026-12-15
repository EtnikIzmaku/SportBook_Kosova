import { apiRequest } from '../../../shared/api/apiClient.js'

export function getMyFacilities() {
  return apiRequest('/api/facilities/mine')
}
