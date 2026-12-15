import { Navigate, useLocation } from 'react-router'

function getUserRoles(user) {
  if (Array.isArray(user?.roles)) return user.roles
  if (typeof user?.role === 'string') return [user.role]
  return []
}

export default function ProtectedRoute({ authState, allowedRoles = [], children }) {
  const location = useLocation()
  const { user, isLoading = false } = authState ?? {}

  if (isLoading) {
    return <p role="status" aria-live="polite">Duke verifikuar sesionin…</p>
  }

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }

  const userRoles = getUserRoles(user)
  if (allowedRoles.length > 0 && !allowedRoles.some((role) => userRoles.includes(role))) {
    return <Navigate to="/unauthorized" replace />
  }

  return children
}
