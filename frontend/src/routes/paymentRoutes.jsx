import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'
import PaymentPage from '../features/payment/pages/PaymentPage.jsx'
import PaymentHistoryPage from '../features/payment/pages/PaymentHistoryPage.jsx'
import PriceRulesPage from '../features/payment/pages/PriceRulesPage.jsx'

export function paymentRoutes(authState) {
  return [
    {
      path: '/partner/price-rules',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <PriceRulesPage />
        </ProtectedRoute>
      ),
    },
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
          <PaymentHistoryPage />
        </ProtectedRoute>
      ),
    },
  ]
}
