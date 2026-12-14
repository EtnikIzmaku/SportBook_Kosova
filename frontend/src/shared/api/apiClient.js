const baseUrl = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export async function apiRequest(path, { method = 'GET', body } = {}) {
  const token = localStorage.getItem('token')

  const response = await fetch(baseUrl + path, {
    method,
    headers: {
      ...(body && { 'Content-Type': 'application/json' }),
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: body && JSON.stringify(body),
  })

  if (response.status === 401) {
    localStorage.removeItem('token')
    window.dispatchEvent(new Event('logout'))
  }

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    throw new Error(data?.detail ?? `Kërkesa dështoi (${response.status})`)
  }

  return data
}
