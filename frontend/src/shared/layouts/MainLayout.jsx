import { Link, NavLink, useNavigate } from 'react-router'
import { useAuth } from '../../features/auth/context/AuthContext.jsx'
import './MainLayout.css'

const roleLinks = {
  PLAYER: [
    { to: '/bookings', label: 'Rezervimet e mia' },
    { to: '/payments', label: 'Pagesat e mia' },
  ],
  OWNER: [
    { to: '/owner/dashboard', label: 'Dashboard' },
    { to: '/owner/facilities', label: 'Fushat e mia' },
    { to: '/owner/bookings', label: 'Rezervimet' },
    { to: '/owner/price-rules', label: 'Çmimet' },
    { to: '/owner/reviews', label: 'Vlerësimet' },
  ],
  ADMIN: [
    { to: '/admin/dashboard', label: 'Dashboard' },
    { to: '/admin/users', label: 'Përdoruesit' },
    { to: '/admin/facilities', label: 'Fushat' },
    { to: '/admin/reviews', label: 'Vlerësimet' },
  ],
}

export default function MainLayout({ children }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const roles = Array.isArray(user?.roles) ? user.roles : []
  const links = [...new Map(roles.flatMap((role) => roleLinks[role] ?? []).map((link) => [link.to, link])).values()]
  const name = user?.fullName || [user?.firstName, user?.lastName].filter(Boolean).join(' ') || user?.name || user?.email || 'Përdorues'

  const handleLogout = () => {
    logout()
    navigate('/', { replace: true })
  }

  return (
    <div className="sb-layout">
      <header className="sb-layout-header">
        <div className="sb-layout-bar">
          <Link className="sb-layout-brand" to="/">SportBook <span>Kosova</span></Link>
          <nav className="sb-layout-nav" aria-label="Navigimi kryesor">
            <NavLink to="/" end>Kreu</NavLink>
            {links.map(({ to, label }) => <NavLink key={to} to={to}>{label}</NavLink>)}
          </nav>
          <div className="sb-layout-account">
            {user ? <><span>{name}</span><button type="button" onClick={handleLogout}>Dil</button></> : <>
              <NavLink to="/login">Hyr</NavLink>
              <NavLink to="/register">Regjistrohu</NavLink>
            </>}
          </div>
        </div>
      </header>
      <div className="sb-layout-content">{children}</div>
      <footer className="sb-layout-footer">© {new Date().getFullYear()} SportBook Kosova</footer>
    </div>
  )
}
