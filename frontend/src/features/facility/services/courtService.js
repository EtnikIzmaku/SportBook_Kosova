import { apiRequest } from '../../../shared/api/apiClient.js'

export function searchCourts({ sportID, city, latitude, longitude }) {
  const params = new URLSearchParams({ sportID, city, latitude, longitude })
  return apiRequest(`/api/courts/search?${params}`)
}

export function getCourt(courtID) {
  return apiRequest(`/api/courts/${courtID}`)
}

export function getSchedules(courtID) {
  return apiRequest(`/api/courts/${courtID}/schedules`)
}

export function getUserLocation(fallback) {
  return new Promise((resolve) => {
    if (!navigator.geolocation) return resolve(fallback)
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => resolve({ latitude: coords.latitude, longitude: coords.longitude }),
      () => resolve(fallback),
      { timeout: 5000 },
    )
  })
}
