const baseUrl = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '')

export async function apiRequest(path, { method = 'GET', body, headers = {}, signal } = {}) {
  if (typeof path !== 'string' || !path.startsWith('/api/')) {
    throw new TypeError('API paths must start with /api/')
  }

  const token = localStorage.getItem('token')
  const isFormData = typeof FormData !== 'undefined' && body instanceof FormData
  const requestHeaders = new Headers(headers)
  requestHeaders.set('Accept', 'application/json')

  if (body !== undefined && !isFormData && !requestHeaders.has('Content-Type')) {
    requestHeaders.set('Content-Type', 'application/json')
  }
  if (token) requestHeaders.set('Authorization', `Bearer ${token}`)

  const response = await fetch(`${baseUrl}${path}`, {
    method,
    headers: requestHeaders,
    body: body === undefined ? undefined : (isFormData || typeof body === 'string' ? body : JSON.stringify(body)),
    signal,
  })

  if (response.status === 401) {
    localStorage.removeItem('token')
    window.dispatchEvent(new Event('logout'))
  }

  const responseText = response.status === 204 ? '' : await response.text()
  let data = null
  if (responseText) {
    try {
      data = JSON.parse(responseText)
    } catch {
      data = responseText
    }
  }

  if (!response.ok) {
    const message = typeof data === 'string'
      ? data
      : data?.detail ?? data?.message ?? data?.title
    throw new Error(message || `Kërkesa dështoi (${response.status})`)
  }

  return data
}
