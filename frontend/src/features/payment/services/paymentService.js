import { apiRequest } from '../../../shared/api/apiClient.js'

export function getQuote(courtID, start, end, options = {}) {
  return apiRequest('/api/payment/quotes', {
    ...options,
    method: 'POST',
    body: { courtID: Number(courtID), start, end },
  })
}

export function getCurrentPrice(courtID, options = {}) {
  return apiRequest(`/api/payment/courts/${encodeURIComponent(courtID)}/current-price`, options)
}
