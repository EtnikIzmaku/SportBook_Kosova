import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'
import PaymentPage from '../features/payment/pages/PaymentPage.jsx'

export function paymentRoutes(authState) {
  return [
    {
      path: '/payments/:bookingID',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <PaymentPage />
        </ProtectedRoute>
      ),
    },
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
