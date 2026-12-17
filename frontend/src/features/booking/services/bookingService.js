import { apiRequest } from '../../../shared/api/apiClient.js'

export function getAvailableSlots(courtID, date, { signal } = {}) {
  if (!courtID || !date) {
    throw new TypeError('ID-ja e fushës dhe data janë të domosdoshme.')
  }

  const params = new URLSearchParams({ date })
  return apiRequest(`/api/courts/${encodeURIComponent(courtID)}/availability?${params}`, { signal })
}

export function createBooking({ courtID, startDateTime, endDateTime }) {
  return apiRequest('/api/bookings', {
    method: 'POST',
    body: { courtID: Number(courtID), startDateTime, endDateTime },
  })
}
