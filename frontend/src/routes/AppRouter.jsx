import { useRoutes } from 'react-router'
import LoginPage from '../features/auth/pages/LoginPage.jsx'
import RegisterPage from '../features/auth/pages/RegisterPage.jsx'
import { bookingRoutes } from './bookingRoutes.jsx'
import { facilityRoutes } from './facilityRoutes.jsx'
import { paymentRoutes } from './paymentRoutes.jsx'
import { reviewRoutes } from './reviewRoutes.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'

const EMPTY_AUTH_STATE = { user: null, isLoading: false }

export default function AppRouter({ authState = EMPTY_AUTH_STATE }) {
  const element = useRoutes([
    ...facilityRoutes(authState),
    ...bookingRoutes(authState),
    ...paymentRoutes(authState),
    ...reviewRoutes(authState),
    { path: '/login', element: <LoginPage /> },
    { path: '/register', element: <RegisterPage /> },
    { path: '/unauthorized', element: <RoutePlaceholder title="Nuk ke qasje në këtë faqe" /> },
    { path: '*', element: <RoutePlaceholder title="Faqja nuk u gjet" /> },
  ])

  return element
}
