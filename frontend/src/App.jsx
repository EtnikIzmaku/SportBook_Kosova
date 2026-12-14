import HomePage from './features/facility/pages/HomePage.jsx'
import FacilityDetailsPage from './features/facility/pages/FacilityDetailsPage.jsx'

export default function App() {
  const courtID = location.pathname.match(/^\/courts\/(\d+)$/)?.[1]
  return courtID ? <FacilityDetailsPage courtID={courtID} /> : <HomePage />
}
