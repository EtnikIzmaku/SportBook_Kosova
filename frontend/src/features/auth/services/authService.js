import { apiRequest } from '../../../shared/api/apiClient.js'

export function login(credentials) {
  return apiRequest('/api/auth/login', {
    method: 'POST',
    body: credentials,
  })
}

export function register(account) {
  return apiRequest('/api/auth/register', {
    method: 'POST',
    body: account,
  })
}
