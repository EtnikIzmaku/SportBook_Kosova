import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'

export function bookingRoutes(authState) {
  return [
    {
      path: '/bookings',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <RoutePlaceholder title="Rezervimet e mia" role="PLAYER" />
        </ProtectedRoute>
      ),
    },
    {
      path: '/bookings/:bookingID',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <RoutePlaceholder title="Detajet e rezervimit" role="PLAYER" />
        </ProtectedRoute>
      ),
    },
  ]
}
