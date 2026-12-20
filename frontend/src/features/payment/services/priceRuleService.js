import { apiRequest } from '../../../shared/api/apiClient.js'

export function getPriceRules(courtID) {
  const params = new URLSearchParams({ courtID: String(courtID) })
  return apiRequest(`/api/payment/price-rules?${params}`)
}

export function createPriceRule(rule) {
  return apiRequest('/api/payment/price-rules', { method: 'POST', body: rule })
}

export function createWeeklyPriceRules(rule) {
  return apiRequest('/api/payment/price-rules/weekly', { method: 'POST', body: rule })
}

export function updatePriceRule(ruleID, rule) {
  return apiRequest(`/api/payment/price-rules/${encodeURIComponent(ruleID)}`, {
    method: 'PUT',
    body: rule,
  })
}

export function activatePriceRule(ruleID) {
  return apiRequest(`/api/payment/price-rules/${encodeURIComponent(ruleID)}/activate`, { method: 'PUT' })
}

export function deactivatePriceRule(ruleID) {
  return apiRequest(`/api/payment/price-rules/${encodeURIComponent(ruleID)}/deactivate`, { method: 'PUT' })
}
