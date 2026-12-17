import ProtectedRoute from './ProtectedRoute.jsx'
import MyBookingsPage from '../features/booking/pages/MyBookingsPage.jsx'
import BookingDetailsPage from '../features/booking/pages/BookingDetailsPage.jsx'
import OwnerBookingsPage from '../features/booking/pages/OwnerBookingsPage.jsx'

export function bookingRoutes(authState) {
  return [
    {
      path: '/partner/bookings',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <OwnerBookingsPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/bookings',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <MyBookingsPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/bookings/:bookingID',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['PLAYER']}>
          <BookingDetailsPage />
        </ProtectedRoute>
      ),
    },
  ]
}
