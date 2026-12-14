import HomePage from './features/facility/pages/HomePage.jsx'
import FacilityDetailsPage from './features/facility/pages/FacilityDetailsPage.jsx'
import LoginPage from './features/auth/pages/LoginPage.jsx'
import RegisterPage from './features/auth/pages/RegisterPage.jsx'

export default function App() {
  const path = location.pathname
  const courtID = path.match(/^\/courts\/(\d+)$/)?.[1]
  if (path === '/login') return <LoginPage />
  if (path === '/register') return <RegisterPage />
  return courtID ? <FacilityDetailsPage courtID={courtID} /> : <HomePage />
}
