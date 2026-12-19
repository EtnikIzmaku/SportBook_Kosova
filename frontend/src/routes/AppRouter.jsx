import { useRoutes } from 'react-router'
import LoginPage from '../features/auth/pages/LoginPage.jsx'
import RegisterPage from '../features/auth/pages/RegisterPage.jsx'
import AdminUsersPage from '../features/auth/pages/AdminUsersPage.jsx'
import { useAuth } from '../features/auth/context/AuthContext.jsx'
import HomePage from '../features/facility/pages/HomePage.jsx'
import { bookingRoutes } from './bookingRoutes.jsx'
import { facilityRoutes } from './facilityRoutes.jsx'
import { paymentRoutes } from './paymentRoutes.jsx'
import { reviewRoutes } from './reviewRoutes.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'
import ProtectedRoute from './ProtectedRoute.jsx'
import OwnerDashboard from '../shared/layouts/OwnerDashboard.jsx'
import AdminDashboard from '../shared/layouts/AdminDashboard.jsx'

export default function AppRouter() {
  const authState = useAuth()
  const element = useRoutes([
    ...facilityRoutes(authState),
    ...bookingRoutes(authState),
    ...paymentRoutes(authState),
    ...reviewRoutes(authState),
    {
      path: '/admin/dashboard',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['ADMIN']}>
          <AdminDashboard />
        </ProtectedRoute>
      ),
    },
    {
      path: '/owner/dashboard',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <OwnerDashboard />
        </ProtectedRoute>
      ),
    },
    {
      path: '/admin/users',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['ADMIN']}>
          <AdminUsersPage />
        </ProtectedRoute>
      ),
    },
    { path: '/', element: <HomePage /> },
    { path: '/login', element: <LoginPage /> },
    { path: '/register', element: <RegisterPage /> },
    { path: '/unauthorized', element: <RoutePlaceholder title="Nuk ke qasje në këtë faqe" /> },
    { path: '*', element: <RoutePlaceholder title="Faqja nuk u gjet" /> },
  ])

  return element
}
