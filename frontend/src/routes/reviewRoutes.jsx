import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'
import SubmitReviewPage from '../features/review/pages/SubmitReviewPage.jsx'
import OwnerReviewsPage from '../features/review/pages/OwnerReviewsPage.jsx'
import AdminReviewsPage from '../features/review/pages/AdminReviewsPage.jsx'

export function reviewRoutes(authState) {
  return [
    {
      path: '/reviews/bookings/:bookingID/new',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <SubmitReviewPage />
        </ProtectedRoute>
      ),
    },
    { path: '/reviews', element: <RoutePlaceholder title="Vlerësimet" /> },
    {
      path: '/partner/reviews',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <OwnerReviewsPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/admin/reviews',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['ADMIN']}>
          <AdminReviewsPage />
        </ProtectedRoute>
      ),
    },
  ]
}
