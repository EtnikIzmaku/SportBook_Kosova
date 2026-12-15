import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'

export function paymentRoutes(authState) {
  return [
    {
      path: '/payments',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <RoutePlaceholder title="Pagesat" role="PLAYER" />
        </ProtectedRoute>
      ),
    },
  ]
}
