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

export function getMyBookings(options = {}) {
  return apiRequest('/api/bookings/me', options)
}

export function getOwnerBookings(options = {}) {
  return apiRequest('/api/bookings/owner', options)
}

export function getBooking(bookingID, options = {}) {
  return apiRequest(`/api/bookings/${encodeURIComponent(bookingID)}`, options)
}

export function cancelBooking(bookingID, reason) {
  return apiRequest(`/api/bookings/${encodeURIComponent(bookingID)}/cancel`, {
    method: 'POST',
    body: { reason },
  })
}
