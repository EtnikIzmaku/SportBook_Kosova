/* eslint-disable react-refresh/only-export-components -- route factories export route definitions, not HMR components */
import { useParams } from 'react-router'
import FacilityDetailsPage from '../features/facility/pages/FacilityDetailsPage.jsx'
import HomePage from '../features/facility/pages/HomePage.jsx'
import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'

export function facilityRoutes(authState) {
  return [
    { path: '/', element: <HomePage /> },
    { path: '/facilities', element: <RoutePlaceholder title="Fushat sportive" /> },
    { path: '/courts/:courtID', element: <FacilityDetailsRoute /> },
    {
      path: '/partner/facilities',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <RoutePlaceholder title="Menaxhimi i fushave" role="OWNER" />
        </ProtectedRoute>
      ),
    },
  ]
}

function FacilityDetailsRoute() {
  const { courtID } = useParams()
  return /^\d+$/.test(courtID ?? '')
    ? <FacilityDetailsPage courtID={courtID} />
    : <RoutePlaceholder title="Fusha nuk u gjet" />
}
