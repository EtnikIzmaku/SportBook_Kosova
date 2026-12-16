/* eslint-disable react-refresh/only-export-components -- route factories export route definitions, not HMR components */
import { useParams } from 'react-router'
import FacilityDetailsPage from '../features/facility/pages/FacilityDetailsPage.jsx'
import MyFacilitiesPage from '../features/facility/pages/MyFacilitiesPage.jsx'
import FacilityFormPage from '../features/facility/pages/FacilityFormPage.jsx'
import FacilityCourtsPage from '../features/facility/pages/FacilityCourtsPage.jsx'
import FacilityApprovalPage from '../features/facility/pages/FacilityApprovalPage.jsx'
import CourtSchedulePage from '../features/facility/pages/CourtSchedulePage.jsx'
import ProtectedRoute from './ProtectedRoute.jsx'
import RoutePlaceholder from './RoutePlaceholder.jsx'

export function facilityRoutes(authState) {
  return [
    { path: '/facilities', element: <RoutePlaceholder title="Fushat sportive" /> },
    { path: '/courts/:courtID', element: <FacilityDetailsRoute /> },
    {
      path: '/partner/facilities',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <MyFacilitiesPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/partner/facilities/new',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <FacilityFormPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/partner/facilities/:facilityID/edit',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <FacilityFormPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/partner/facilities/:facilityID/courts',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <FacilityCourtsPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/admin/facilities',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['ADMIN']}>
          <FacilityApprovalPage />
        </ProtectedRoute>
      ),
    },
    {
      path: '/partner/courts/:courtID/schedule',
      element: (
        <ProtectedRoute authState={authState} allowedRoles={['OWNER']}>
          <CourtSchedulePage />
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
