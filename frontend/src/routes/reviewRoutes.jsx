import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'

export function reviewRoutes(authState) {
  return [
    { path: '/reviews', element: <RoutePlaceholder title="Vlerësimet" /> },
    {
      path: '/partner/reviews',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <RoutePlaceholder title="Vlerësimet e objektit" role="OWNER" />
        </ProtectedRoute>
      ),
    },
    {
      path: '/admin/reviews',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['ADMIN']}>
          <RoutePlaceholder title="Moderimi i vlerësimeve" role="ADMIN" />
        </ProtectedRoute>
      ),
    },
  ]
}
