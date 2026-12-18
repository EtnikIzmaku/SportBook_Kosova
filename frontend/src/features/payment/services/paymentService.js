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

export function simulatePayment(bookingID, method = 'CARD', simulateFailure = false) {
  return apiRequest('/api/payments', {
    method: 'POST',
    body: { bookingID: Number(bookingID), method, simulateFailure },
  })
}

export function getMyPayments(options = {}) {
  return apiRequest('/api/payments/me', options)
}

export function refundPayment(paymentID, amount) {
  return apiRequest(`/api/payments/${encodeURIComponent(paymentID)}/refunds`, {
    method: 'POST',
    body: { amount: Number(amount) },
  })
}
